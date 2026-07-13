package com.sleeppet.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sleeppet.domain.model.PetType
import com.sleeppet.domain.pet.PetAccessory
import com.sleeppet.domain.pet.PetPose
import com.sleeppet.domain.pet.PetVisualState
import com.sleeppet.ui.components.character.CharacterAvatar
import com.sleeppet.ui.theme.SleepPetSpacing
import com.sleeppet.ui.theme.SleepPetTheme

@Composable
fun PetAppearance(
    visualState: PetVisualState,
    modifier: Modifier = Modifier,
    size: Dp = 148.dp,
) {
    CharacterAvatar(
        character = visualState.petType,
        state = visualState.pose,
        accessory = visualState.accessory,
        modifier = modifier,
        size = size,
    )
}

@Composable
fun PetAvatar(
    petType: PetType,
    modifier: Modifier = Modifier,
    pose: PetPose = PetPose.NORMAL,
    accessory: PetAccessory = PetAccessory.NONE,
    size: Dp = 112.dp,
) {
    CharacterAvatar(
        character = petType,
        state = pose,
        accessory = accessory,
        modifier = modifier,
        size = size,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0E1118)
@Composable
private fun PetAvatarTypesPreview() {
    SleepPetTheme {
        Row(
            modifier = Modifier.padding(SleepPetSpacing.Large),
            horizontalArrangement = Arrangement.spacedBy(SleepPetSpacing.Medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PetAvatar(petType = PetType.CAT)
            PetAvatar(petType = PetType.DOG)
            PetAvatar(petType = PetType.JELLYFISH)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0E1118)
@Composable
private fun PetAppearanceStatesPreview() {
    SleepPetTheme {
        Column(
            modifier = Modifier.padding(SleepPetSpacing.Large),
            verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Medium),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(SleepPetSpacing.Medium)) {
                PetAppearance(
                    visualState = PetVisualState(
                        petType = PetType.CAT,
                        pose = PetPose.NORMAL,
                        accessory = PetAccessory.SLEEP_HAT,
                    ),
                    size = 96.dp,
                )
                PetAppearance(
                    visualState = PetVisualState(
                        petType = PetType.CAT,
                        pose = PetPose.WAITING_WITH_PILLOW,
                    ),
                    size = 96.dp,
                )
                PetAppearance(
                    visualState = PetVisualState(
                        petType = PetType.CAT,
                        pose = PetPose.WAITING_WITH_BLANKET,
                    ),
                    size = 96.dp,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(SleepPetSpacing.Medium)) {
                PetAppearance(
                    visualState = PetVisualState(
                        petType = PetType.CAT,
                        pose = PetPose.WAITING_AT_SCREEN_EDGE,
                    ),
                    size = 96.dp,
                )
                PetAppearance(
                    visualState = PetVisualState(
                        petType = PetType.CAT,
                        pose = PetPose.SLEEPING_CURLED,
                    ),
                    size = 96.dp,
                )
                PetAppearance(
                    visualState = PetVisualState(
                        petType = PetType.CAT,
                        pose = PetPose.SLEEPING_WITH_FLOWER,
                    ),
                    size = 96.dp,
                )
            }
        }
    }
}
