package com.sleeppet.ui.setup

import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.res.painterResource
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

private enum class SetupPage {
    DETAILS,
    WATCHED_APPS,
}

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
    var page by remember { mutableStateOf(SetupPage.DETAILS) }
    var showDetailsErrors by remember { mutableStateOf(false) }
    var showWatchedAppsErrors by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var timePickerTarget by remember { mutableStateOf<TimePickerTarget?>(null) }
    val scope = rememberCoroutineScope()
    val errors = remember(form) {
        com.sleeppet.domain.setup.SleepGuardSetupValidator.validate(form.toDraft())
    }
    val detailsErrors = errors - SleepGuardSetupError.NO_WATCHED_APPS_SELECTED

    BackHandler(enabled = page == SetupPage.WATCHED_APPS) {
        page = SetupPage.DETAILS
    }

    when (page) {
        SetupPage.DETAILS -> SleepGuardDetailsPage(
            form = form,
            onFormChanged = onFormChanged,
            errors = if (showDetailsErrors) detailsErrors else emptySet(),
            onStartTimeClick = { timePickerTarget = TimePickerTarget.START },
            onEndTimeClick = { timePickerTarget = TimePickerTarget.END },
            onConfirm = {
                showDetailsErrors = true
                if (detailsErrors.isEmpty()) {
                    page = SetupPage.WATCHED_APPS
                }
            },
        )

        SetupPage.WATCHED_APPS -> WatchedAppsPage(
            form = form,
            onFormChanged = onFormChanged,
            showSelectionError = showWatchedAppsErrors && SleepGuardSetupError.NO_WATCHED_APPS_SELECTED in errors,
            saving = saving,
            onBack = { page = SetupPage.DETAILS },
            onComplete = {
                showWatchedAppsErrors = true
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
        )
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
private fun SleepGuardDetailsPage(
    form: SetupFormState,
    onFormChanged: (SetupFormState) -> Unit,
    errors: Set<SleepGuardSetupError>,
    onStartTimeClick: () -> Unit,
    onEndTimeClick: () -> Unit,
    onConfirm: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = SleepPetSpacing.Large,
                top = SleepPetSpacing.XXLarge,
                end = SleepPetSpacing.Large,
                bottom = SleepPetSpacing.Large,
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
                        onClick = onStartTimeClick,
                        modifier = Modifier.weight(1f),
                    )
                    TimeChoiceCard(
                        title = androidx.compose.ui.res.stringResource(R.string.setup_end_time),
                        time = form.sleepEndMinute,
                        onClick = onEndTimeClick,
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
            if (errors.isNotEmpty()) {
                item {
                    SleepPetCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(SleepPetSpacing.Large),
                            verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small),
                        ) {
                            if (SleepGuardSetupError.EQUAL_SLEEP_TIMES in errors) {
                                SetupErrorText(androidx.compose.ui.res.stringResource(R.string.setup_error_equal_time))
                            }
                            if (SleepGuardSetupError.INVALID_REMINDER_THRESHOLD in errors) {
                                SetupErrorText(androidx.compose.ui.res.stringResource(R.string.setup_error_invalid_threshold))
                            }
                        }
                    }
                }
            }
        }

        SleepPetPrimaryButton(
            text = androidx.compose.ui.res.stringResource(R.string.setup_details_confirm),
            onClick = onConfirm,
            modifier = Modifier
                .padding(horizontal = SleepPetSpacing.Large, vertical = SleepPetSpacing.Medium)
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun WatchedAppsPage(
    form: SetupFormState,
    onFormChanged: (SetupFormState) -> Unit,
    showSelectionError: Boolean,
    saving: Boolean,
    onBack: () -> Unit,
    onComplete: () -> Unit,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredApps = remember(form.watchedApps, searchQuery) {
        val query = searchQuery.trim()
        if (query.isEmpty()) {
            form.watchedApps
        } else {
            form.watchedApps.filter { app ->
                app.displayName.contains(query, ignoreCase = true) ||
                    app.id.contains(query, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = SleepPetSpacing.Large,
                top = SleepPetSpacing.Medium,
                end = SleepPetSpacing.Large,
                bottom = SleepPetSpacing.Large,
            ),
            verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Large),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small),
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = androidx.compose.ui.res.stringResource(R.string.setup_back),
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    SetupSectionTitle(androidx.compose.ui.res.stringResource(R.string.setup_watched_apps_title))
                }
            }
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = {
                        Text(androidx.compose.ui.res.stringResource(R.string.setup_watched_apps_search))
                    },
                )
            }
            if (filteredApps.isEmpty()) {
                item {
                    SleepPetCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = androidx.compose.ui.res.stringResource(R.string.setup_watched_apps_empty),
                            modifier = Modifier.padding(SleepPetSpacing.Large),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
            items(filteredApps, key = WatchedApp::id) { app ->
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
            if (showSelectionError) {
                item {
                    SleepPetCard(modifier = Modifier.fillMaxWidth()) {
                        SetupErrorText(
                            text = androidx.compose.ui.res.stringResource(R.string.setup_error_no_apps),
                            modifier = Modifier.padding(SleepPetSpacing.Large),
                        )
                    }
                }
            }
        }

        SleepPetPrimaryButton(
            text = androidx.compose.ui.res.stringResource(R.string.setup_start_button),
            onClick = onComplete,
            modifier = Modifier
                .padding(horizontal = SleepPetSpacing.Large, vertical = SleepPetSpacing.Medium)
                .fillMaxWidth(),
            enabled = !saving,
        )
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
private fun SetupErrorText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        color = MaterialTheme.colorScheme.tertiary,
        style = MaterialTheme.typography.bodyMedium,
    )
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
            Checkbox(
                checked = app.isSelected,
                onCheckedChange = { onClick() },
                modifier = Modifier.align(Alignment.CenterVertically),
            )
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
