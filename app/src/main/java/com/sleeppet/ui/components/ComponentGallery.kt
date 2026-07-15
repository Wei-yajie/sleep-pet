package com.sleeppet.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sleeppet.domain.model.PetType
import com.sleeppet.domain.pet.PetPose
import com.sleeppet.domain.pet.PetVisualState
import com.sleeppet.ui.theme.SleepPetSpacing
import com.sleeppet.ui.theme.SleepPetTheme

private data class GalleryPetOption(
    val petType: PetType,
    val label: String,
)

private data class GalleryPoseOption(
    val pose: PetPose,
    val label: String,
)

private val galleryPetOptions = listOf(
    GalleryPetOption(PetType.CAT, "小猫"),
    GalleryPetOption(PetType.DOG, "小狗"),
    GalleryPetOption(PetType.JELLYFISH, "水母"),
)

private val galleryPoseOptions = listOf(
    GalleryPoseOption(PetPose.NORMAL, "普通"),
    GalleryPoseOption(PetPose.YAWNING, "轻轻打哈欠"),
    GalleryPoseOption(PetPose.WAITING_SITTING, "坐着等待"),
    GalleryPoseOption(PetPose.WAITING_WITH_PILLOW, "枕头等待"),
    GalleryPoseOption(PetPose.WAITING_WITH_BLANKET, "毯子等待"),
    GalleryPoseOption(PetPose.WAITING_AT_SCREEN_EDGE, "屏幕边等待"),
    GalleryPoseOption(PetPose.SLEEPING_CURLED, "蜷着睡觉"),
    GalleryPoseOption(PetPose.SLEEPING_WITH_FLOWER, "抱花睡觉"),
)

@Composable
fun SleepPetComponentGalleryScreen(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        SleepPetComponentGallery(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState()),
        )
    }
}

@Composable
fun SleepPetComponentGallery(modifier: Modifier = Modifier) {
    var selectedPetIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedPoseIndex by rememberSaveable { mutableIntStateOf(0) }

    val petOption = galleryPetOptions[selectedPetIndex]
    val poseOption = galleryPoseOptions[selectedPoseIndex]

    Column(
        modifier = modifier.padding(SleepPetSpacing.Large),
        verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Large),
    ) {
        Text(
            text = "Sleep Pet 组件展示",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = "切换宠物和姿态，检查 D01 的完整视觉状态。",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )

        GallerySectionTitle(text = "宠物外观")
        PetAppearance(
            visualState = PetVisualState(
                petType = petOption.petType,
                pose = poseOption.pose,
            ),
            modifier = Modifier.align(Alignment.CenterHorizontally),
            size = 180.dp,
        )
        Text(
            text = "${petOption.label} · ${poseOption.label}",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        SleepPetSegmentedTabs(
            options = galleryPetOptions.map { it.label },
            selectedIndex = selectedPetIndex,
            onSelected = { selectedPetIndex = it },
            modifier = Modifier.fillMaxWidth(),
        )
        GalleryPoseSelector(
            selectedPoseIndex = selectedPoseIndex,
            onPoseSelected = { selectedPoseIndex = it },
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.72f))
        GallerySectionTitle(text = "三种宠物")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            galleryPetOptions.forEach { option ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    PetAvatar(petType = option.petType, size = 72.dp)
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.72f))
        GallerySectionTitle(text = "基础组件")
        SleepPetSegmentedTabs(
            options = listOf("周回顾", "月回顾", "年回顾"),
            selectedIndex = 0,
            onSelected = {},
            modifier = Modifier.fillMaxWidth(),
        )
        SleepPetCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "今晚不用变完美，先休息就好。",
                modifier = Modifier.padding(SleepPetSpacing.Large),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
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
        SleepPetChatBubble(
            text = "好呀，我们聊两句。",
            side = ChatBubbleSide.USER,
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

@Composable
private fun GalleryPoseSelector(
    selectedPoseIndex: Int,
    onPoseSelected: (Int) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columnCount = if (maxWidth < 360.dp) 1 else 2
        val indexedOptions = remember(columnCount) {
            galleryPoseOptions.withIndex().toList().chunked(columnCount)
        }

        Column(verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small)) {
            indexedOptions.forEach { rowOptions ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SleepPetSpacing.Small),
                ) {
                    rowOptions.forEach { indexedOption ->
                        SleepPetSelectableCard(
                            title = indexedOption.value.label,
                            selected = indexedOption.index == selectedPoseIndex,
                            onClick = { onPoseSelected(indexedOption.index) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowOptions.size < columnCount) {
                        repeat(columnCount - rowOptions.size) {
                            Box(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GallerySectionTitle(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.titleMedium,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0E1118)
@Composable
private fun SleepPetComponentGalleryPreview() {
    SleepPetTheme {
        SleepPetComponentGalleryScreen()
    }
}
