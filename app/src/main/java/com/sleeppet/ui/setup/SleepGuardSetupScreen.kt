package com.sleeppet.ui.setup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sleeppet.R
import com.sleeppet.app.AppContainer
import com.sleeppet.domain.model.PetType
import com.sleeppet.domain.model.WatchedApp
import com.sleeppet.domain.setup.CompleteSleepGuardSetup
import com.sleeppet.domain.setup.CompleteSleepGuardSetupResult
import com.sleeppet.domain.setup.SleepGuardSetupDraft
import com.sleeppet.domain.setup.SleepGuardSetupError
import com.sleeppet.domain.setup.formatSleepGuardTime
import com.sleeppet.ui.components.PetAvatar
import com.sleeppet.ui.components.SleepPetCard
import com.sleeppet.ui.components.SleepPetPrimaryButton
import com.sleeppet.ui.theme.SleepPetShapes
import com.sleeppet.ui.theme.SleepPetSpacing
import kotlinx.coroutines.launch

private data class SetupFormState(
    val petType: PetType = PetType.CAT,
    val sleepStartMinute: Int = 23 * 60,
    val sleepEndMinute: Int = 7 * 60,
    val reminderThresholdMinutes: Int = 10,
    val watchedApps: List<WatchedApp> = emptyList(),
)

@Composable
fun SleepGuardSetupRoute(
    container: AppContainer,
    onSetupCompleted: (String) -> Unit,
) {
    var form by remember { mutableStateOf<SetupFormState?>(null) }
    LaunchedEffect(container) {
        val draft = container.prepareSleepGuardSetup()
        form = draft.toFormState()
    }

    val readyForm = form
    if (readyForm == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(SleepPetSpacing.Medium))
                Text(
                    text = androidx.compose.ui.res.stringResource(R.string.setup_loading),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    } else {
        SleepGuardSetupScreen(
            form = readyForm,
            onFormChanged = { form = it },
            onComplete = { draft ->
                onSetupCompleted(draft.watchedApps.first { it.isSelected }.id)
            },
            completeSetup = container.completeSleepGuardSetup,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SleepGuardSetupScreen(
    form: SetupFormState,
    onFormChanged: (SetupFormState) -> Unit,
    onComplete: (SleepGuardSetupDraft) -> Unit,
    completeSetup: CompleteSleepGuardSetup,
) {
    var showErrors by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var timePickerTarget by remember { mutableStateOf<TimePickerTarget?>(null) }
    val scope = rememberCoroutineScope()
    val errors = remember(form) {
        com.sleeppet.domain.setup.SleepGuardSetupValidator.validate(form.toDraft())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = SleepPetSpacing.Large,
            vertical = SleepPetSpacing.XXLarge,
        ),
        verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Large),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small)) {
                Text(
                    text = androidx.compose.ui.res.stringResource(R.string.setup_title),
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = androidx.compose.ui.res.stringResource(R.string.setup_subtitle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        item {
            SetupSectionTitle(androidx.compose.ui.res.stringResource(R.string.setup_pet_title))
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small)) {
                PetType.entries.forEach { petType ->
                    PetChoice(
                        petType = petType,
                        selected = form.petType == petType,
                        onClick = { onFormChanged(form.copy(petType = petType)) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        item {
            SetupSectionTitle(androidx.compose.ui.res.stringResource(R.string.setup_sleep_time_title))
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(SleepPetSpacing.Medium)) {
                TimeChoiceCard(
                    title = androidx.compose.ui.res.stringResource(R.string.setup_start_time),
                    time = form.sleepStartMinute,
                    onClick = { timePickerTarget = TimePickerTarget.START },
                    modifier = Modifier.weight(1f),
                )
                TimeChoiceCard(
                    title = androidx.compose.ui.res.stringResource(R.string.setup_end_time),
                    time = form.sleepEndMinute,
                    onClick = { timePickerTarget = TimePickerTarget.END },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            SetupSectionTitle(androidx.compose.ui.res.stringResource(R.string.setup_threshold_title))
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small)) {
                listOf(5, 10, 15).forEach { minutes ->
                    FilterChip(
                        selected = form.reminderThresholdMinutes == minutes,
                        onClick = { onFormChanged(form.copy(reminderThresholdMinutes = minutes)) },
                        label = { Text(androidx.compose.ui.res.stringResource(R.string.setup_threshold_minutes, minutes)) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        item {
            SetupSectionTitle(androidx.compose.ui.res.stringResource(R.string.setup_watched_apps_title))
        }
        items(form.watchedApps, key = WatchedApp::id) { app ->
            WatchedAppChoice(
                app = app,
                onClick = {
                    onFormChanged(
                        form.copy(
                            watchedApps = form.watchedApps.map { current ->
                                if (current.id == app.id) current.copy(isSelected = !current.isSelected) else current
                            },
                        ),
                    )
                },
            )
        }
        item {
            Text(
                text = androidx.compose.ui.res.stringResource(R.string.setup_watched_apps_note),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (showErrors && errors.isNotEmpty()) {
            item {
                SleepPetCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(SleepPetSpacing.Large),
                        verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small),
                    ) {
                        if (SleepGuardSetupError.EQUAL_SLEEP_TIMES in errors) {
                            SetupErrorText(androidx.compose.ui.res.stringResource(R.string.setup_error_equal_time))
                        }
                        if (SleepGuardSetupError.NO_WATCHED_APPS_SELECTED in errors) {
                            SetupErrorText(androidx.compose.ui.res.stringResource(R.string.setup_error_no_apps))
                        }
                        if (SleepGuardSetupError.INVALID_REMINDER_THRESHOLD in errors) {
                            SetupErrorText(androidx.compose.ui.res.stringResource(R.string.setup_error_invalid_threshold))
                        }
                    }
                }
            }
        }
        item {
            SleepPetPrimaryButton(
                text = androidx.compose.ui.res.stringResource(R.string.setup_start_button),
                onClick = {
                    showErrors = true
                    if (errors.isEmpty() && !saving) {
                        saving = true
                        scope.launch {
                            when (completeSetup(form.toDraft())) {
                                CompleteSleepGuardSetupResult.Success -> onComplete(form.toDraft())
                                is CompleteSleepGuardSetupResult.Invalid -> Unit
                            }
                            saving = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !saving,
            )
        }
    }

    timePickerTarget?.let { target ->
        key(target) {
            val currentMinute = if (target == TimePickerTarget.START) form.sleepStartMinute else form.sleepEndMinute
            val timeState = rememberTimePickerState(
                initialHour = currentMinute / 60,
                initialMinute = currentMinute % 60,
                is24Hour = true,
            )
            TimePickerDialog(
                state = timeState,
                onDismiss = { timePickerTarget = null },
                onConfirm = {
                    val minute = timeState.hour * 60 + timeState.minute
                    onFormChanged(
                        if (target == TimePickerTarget.START) form.copy(sleepStartMinute = minute)
                        else form.copy(sleepEndMinute = minute),
                    )
                    timePickerTarget = null
                },
            )
        }
    }
}

@Composable
private fun SetupSectionTitle(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
private fun SetupErrorText(text: String) {
    Text(text = text, color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun PetChoice(
    petType: PetType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = when (petType) {
        PetType.CAT -> androidx.compose.ui.res.stringResource(R.string.setup_pet_cat)
        PetType.DOG -> androidx.compose.ui.res.stringResource(R.string.setup_pet_dog)
        PetType.JELLYFISH -> androidx.compose.ui.res.stringResource(R.string.setup_pet_jellyfish)
    }
    Surface(
        onClick = onClick,
        modifier = modifier.semantics {
            role = Role.RadioButton
            this.selected = selected
        },
        shape = SleepPetShapes.Medium,
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(vertical = SleepPetSpacing.Medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small),
        ) {
            PetAvatar(petType = petType, size = 72.dp)
            Text(text = name, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun TimeChoiceCard(
    title: String,
    time: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = SleepPetShapes.Medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(SleepPetSpacing.Large), verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.XSmall)) {
            Text(text = title, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
            Text(text = formatSleepGuardTime(time), color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun WatchedAppChoice(
    app: WatchedApp,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                role = Role.Checkbox
                selected = app.isSelected
            },
        shape = SleepPetShapes.Medium,
        color = if (app.isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (app.isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = SleepPetSpacing.Large, vertical = SleepPetSpacing.Medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SleepPetSpacing.Medium),
        ) {
            AppIcon(app)
            Text(text = app.displayName, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium)
            Checkbox(checked = app.isSelected, onCheckedChange = { onClick() })
        }
    }
}

@Composable
private fun AppIcon(app: WatchedApp) {
    val color = when (app.iconKey) {
        "video" -> MaterialTheme.colorScheme.tertiary
        "social" -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = app.displayName.take(1),
            color = color,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    state: TimePickerState,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(androidx.compose.ui.res.stringResource(R.string.setup_time_picker_title)) },
        text = { TimeInput(state = state) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(androidx.compose.ui.res.stringResource(R.string.setup_time_picker_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(androidx.compose.ui.res.stringResource(R.string.setup_time_picker_cancel)) }
        },
    )
}

private enum class TimePickerTarget { START, END }

private fun SleepGuardSetupDraft.toFormState() = SetupFormState(
    petType = petType,
    sleepStartMinute = sleepStartMinute,
    sleepEndMinute = sleepEndMinute,
    reminderThresholdMinutes = reminderThresholdMinutes,
    watchedApps = watchedApps,
)

private fun SetupFormState.toDraft() = SleepGuardSetupDraft(
    petType = petType,
    sleepStartMinute = sleepStartMinute,
    sleepEndMinute = sleepEndMinute,
    reminderThresholdMinutes = reminderThresholdMinutes,
    watchedApps = watchedApps,
)
