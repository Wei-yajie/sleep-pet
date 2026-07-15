package com.sleeppet.ui.components.character

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sleeppet.domain.model.PetType
import com.sleeppet.domain.pet.PetPose
import com.sleeppet.ui.theme.SleepPetTheme

@Composable
fun CharacterAvatar(
    character: PetType,
    state: PetPose,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    paused: Boolean = false,
    reducedMotion: Boolean = false,
    decorative: Boolean = false,
    contentDescription: String? = null,
    onPress: (() -> Unit)? = null,
) {
    val interactionModifier = if (onPress != null) {
        Modifier.clickable(role = Role.Button, onClick = onPress)
    } else {
        Modifier
    }
    val semanticsModifier = if (decorative) {
        Modifier
    } else {
        Modifier.semantics {
            this.contentDescription = contentDescription ?: characterContentDescription(
                character = character,
                state = state,
            )
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .then(interactionModifier)
            .then(semanticsModifier),
        contentAlignment = Alignment.Center,
    ) {
        CharacterFallbackImage(
            character = character,
            state = state,
            paused = paused,
            reducedMotion = reducedMotion,
        )
    }
}

@Composable
private fun CharacterFallbackImage(
    character: PetType,
    state: PetPose,
    @Suppress("UNUSED_PARAMETER") paused: Boolean,
    @Suppress("UNUSED_PARAMETER") reducedMotion: Boolean,
) {
    // D01 uses complete static appearances. Future animation runtimes can replace this layer.
    val fallbackResource = CharacterAvatarAssets.fallbackResource(
        character = character,
        state = state,
    )
    Image(
        painter = painterResource(id = fallbackResource),
        contentDescription = null,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Fit,
    )
}

private fun characterContentDescription(
    character: PetType,
    state: PetPose,
): String {
    val pet = when (character) {
        PetType.CAT -> "小猫"
        PetType.DOG -> "小狗"
        PetType.JELLYFISH -> "水母"
    }
    val stateText = when (state) {
        PetPose.NORMAL -> "安静陪伴"
        PetPose.YAWNING -> "轻轻打哈欠"
        PetPose.WAITING_SITTING -> "坐着等你"
        PetPose.WAITING_WITH_PILLOW -> "靠着枕头等你"
        PetPose.WAITING_WITH_BLANKET -> "盖着毯子等你"
        PetPose.WAITING_AT_SCREEN_EDGE -> "靠在屏幕边等你"
        PetPose.SLEEPING_CURLED -> "蜷着睡觉"
        PetPose.SLEEPING_WITH_FLOWER -> "抱着小花睡觉"
    }
    return "$pet，$stateText"
}

@Preview(showBackground = true, backgroundColor = 0xFF0E1118)
@Composable
private fun CharacterAvatarPreview() {
    SleepPetTheme {
        CharacterAvatar(
            character = PetType.CAT,
            state = PetPose.WAITING_WITH_PILLOW,
            size = 128.dp,
        )
    }
}
