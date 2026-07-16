package com.sleeppet.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sleeppet.R
import com.sleeppet.domain.model.PetType
import com.sleeppet.domain.pet.PetPose
import com.sleeppet.ui.components.PetAppearance
import com.sleeppet.ui.components.SleepPetPrimaryButton
import com.sleeppet.ui.components.SleepPetSecondaryButton
import com.sleeppet.ui.theme.SleepPetSpacing

/** The real app entry after onboarding; it is deliberately not a demo-status page. */
@Composable
fun SleepPetHomeScreen(
    petType: PetType,
    onStartBedtime: () -> Unit,
    onEditSetup: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = SleepPetSpacing.Large),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.home_greeting),
                modifier = Modifier.offset(y = (-8).dp),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(modifier = Modifier.height(SleepPetSpacing.XLarge))
            PetAppearance(
                visualState = com.sleeppet.domain.pet.PetVisualState(
                    petType = petType,
                    pose = PetPose.NORMAL,
                ),
                size = 220.dp,
            )
            Spacer(modifier = Modifier.height(SleepPetSpacing.Large))
            Text(
                text = stringResource(R.string.home_companion_copy),
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small),
        ) {
            SleepPetPrimaryButton(
                text = stringResource(R.string.home_start_bedtime),
                onClick = onStartBedtime,
                modifier = Modifier.fillMaxWidth(),
            )
            SleepPetSecondaryButton(
                text = stringResource(R.string.home_edit_setup),
                onClick = onEditSetup,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(SleepPetSpacing.Small))
        }
    }
}
