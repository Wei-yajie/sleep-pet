package com.sleeppet.ui.components

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sleeppet.domain.model.PetType
import com.sleeppet.domain.pet.PetAccessory
import com.sleeppet.domain.pet.PetPose
import com.sleeppet.domain.pet.PetVisualState
import com.sleeppet.ui.theme.SleepPetTheme
import com.sleeppet.ui.theme.SleepPetSpacing

@Composable
fun SleepPetComponentGalleryScreen(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        SleepPetComponentGallery(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        )
    }
}

@Composable
fun SleepPetComponentGallery(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(SleepPetSpacing.Large),
        verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Large),
    ) {
        Text(
            text = "Sleep Pet components",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(SleepPetSpacing.Medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PetAvatar(petType = PetType.CAT, size = 86.dp)
            PetAvatar(petType = PetType.DOG, size = 86.dp)
            PetAvatar(petType = PetType.JELLYFISH, size = 86.dp)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PetAppearance(
                visualState = PetVisualState(
                    petType = PetType.CAT,
                    pose = PetPose.WAITING_WITH_PILLOW,
                    accessory = PetAccessory.SLEEP_HAT,
                ),
                size = 82.dp,
            )
            PetAppearance(
                visualState = PetVisualState(
                    petType = PetType.DOG,
                    pose = PetPose.SLEEPING_CURLED,
                ),
                size = 82.dp,
            )
            PetAppearance(
                visualState = PetVisualState(
                    petType = PetType.JELLYFISH,
                    pose = PetPose.SLEEPING_WITH_FLOWER,
                ),
                size = 82.dp,
            )
        }
        SleepPetSegmentedTabs(
            options = listOf("周回顾", "月回顾", "年回顾"),
            selectedIndex = 0,
            onSelected = {},
            modifier = Modifier.fillMaxWidth(),
        )
        SleepPetSelectableCard(
            title = "小猫",
            subtitle = "今晚安静陪你",
            selected = true,
            onClick = {},
            leading = {
                PetAvatar(petType = PetType.CAT, size = 48.dp)
            },
        )
        SleepPetChatBubble(
            text = "已经很晚啦。要不要和我聊两句就睡？",
            side = ChatBubbleSide.PET,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small)) {
            CalendarDayCell(
                dayLabel = "10",
                weekdayLabel = "周五",
                hasFlower = true,
                isCurrentDate = true,
                modifier = Modifier.size(76.dp),
            )
            CalendarDayCell(
                dayLabel = "11",
                weekdayLabel = "周六",
                modifier = Modifier.size(76.dp),
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small),
        ) {
            SleepPetPrimaryButton(
                text = "和我聊聊",
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
            )
            SleepPetSecondaryButton(
                text = "稍后",
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
            )
            SleepPetTextButton(
                text = "今晚不提醒",
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0E1118)
@Composable
private fun SleepPetComponentGalleryPreview() {
    SleepPetTheme {
        SleepPetComponentGalleryScreen()
    }
}
