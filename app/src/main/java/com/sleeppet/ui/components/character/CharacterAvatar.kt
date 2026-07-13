package com.sleeppet.ui.components.character

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sleeppet.domain.model.PetType
import com.sleeppet.domain.pet.PetAccessory
import com.sleeppet.domain.pet.PetPose
import com.sleeppet.ui.theme.SleepPetTheme

@Composable
fun CharacterAvatar(
    character: PetType,
    state: PetPose,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    accessory: PetAccessory = PetAccessory.NONE,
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
                accessory = accessory,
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

        if (accessory == PetAccessory.SLEEP_HAT && !stateAlreadyIncludesSleepHat(character, state)) {
            SleepHatOverlay(
                character = character,
                state = state,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun CharacterFallbackImage(
    character: PetType,
    state: PetPose,
    paused: Boolean,
    reducedMotion: Boolean,
) {
    // Static fallback is used for both normal MVP rendering and reduced-motion mode.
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

@Composable
private fun SleepHatOverlay(
    character: PetType,
    state: PetPose,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawSleepHatOverlay(character = character, state = state)
    }
}

private fun stateAlreadyIncludesSleepHat(
    character: PetType,
    state: PetPose,
): Boolean {
    return state == PetPose.YAWNING ||
        (state == PetPose.SLEEPING_CURLED && character != PetType.CAT) ||
        state == PetPose.WAITING_WITH_BLANKET
}

private fun DrawScope.drawSleepHatOverlay(
    character: PetType,
    state: PetPose,
) {
    val w = size.width
    val h = size.height
    val centerX = when (state) {
        PetPose.WAITING_AT_SCREEN_EDGE -> w * 0.43f
        PetPose.SLEEPING_CURLED -> w * 0.41f
        PetPose.SLEEPING_WITH_FLOWER -> w * 0.42f
        else -> w * 0.5f
    }
    val top = when {
        character == PetType.JELLYFISH -> h * 0.06f
        state == PetPose.SLEEPING_CURLED || state == PetPose.SLEEPING_WITH_FLOWER -> h * 0.12f
        else -> h * 0.03f
    }
    val brimTop = top + h * 0.16f
    val brimWidth = when (character) {
        PetType.JELLYFISH -> w * 0.32f
        else -> w * 0.38f
    }
    val brimHeight = h * 0.055f
    val capColor = Color(0xFF7DA1D9)
    val capShadow = Color(0xFF5E83C7)
    val trimColor = Color(0xFFFFF7EA)

    val capPath = Path().apply {
        moveTo(centerX - brimWidth * 0.44f, brimTop + brimHeight * 0.15f)
        cubicTo(
            centerX - brimWidth * 0.14f,
            top - h * 0.035f,
            centerX + brimWidth * 0.32f,
            top + h * 0.03f,
            centerX + brimWidth * 0.45f,
            brimTop + brimHeight * 0.2f,
        )
        lineTo(centerX + brimWidth * 0.18f, brimTop + brimHeight * 0.88f)
        cubicTo(
            centerX - brimWidth * 0.03f,
            brimTop + brimHeight * 0.45f,
            centerX - brimWidth * 0.22f,
            brimTop + brimHeight * 0.44f,
            centerX - brimWidth * 0.44f,
            brimTop + brimHeight * 0.15f,
        )
        close()
    }

    drawPath(path = capPath, color = capColor)
    drawCircle(
        color = trimColor,
        radius = w * 0.035f,
        center = Offset(centerX + brimWidth * 0.46f, brimTop + brimHeight * 0.12f),
    )
    drawRoundRect(
        color = trimColor,
        topLeft = Offset(centerX - brimWidth * 0.5f, brimTop),
        size = Size(brimWidth, brimHeight),
        cornerRadius = CornerRadius(brimHeight * 0.65f, brimHeight * 0.65f),
    )
    drawRoundRect(
        color = capShadow.copy(alpha = 0.38f),
        topLeft = Offset(centerX - brimWidth * 0.48f, brimTop + brimHeight * 0.62f),
        size = Size(brimWidth * 0.92f, brimHeight * 0.18f),
        cornerRadius = CornerRadius(brimHeight * 0.3f, brimHeight * 0.3f),
    )
    drawStar(
        center = Offset(centerX - brimWidth * 0.12f, top + h * 0.07f),
        radius = w * 0.026f,
        color = trimColor.copy(alpha = 0.95f),
    )
    drawCircle(
        color = trimColor.copy(alpha = 0.75f),
        radius = w * 0.011f,
        center = Offset(centerX + brimWidth * 0.14f, top + h * 0.085f),
    )
}

private fun DrawScope.drawStar(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val path = Path()
    repeat(10) { index ->
        val angle = Math.toRadians(-90.0 + index * 36.0)
        val pointRadius = if (index % 2 == 0) radius else radius * 0.45f
        val point = Offset(
            x = center.x + kotlin.math.cos(angle).toFloat() * pointRadius,
            y = center.y + kotlin.math.sin(angle).toFloat() * pointRadius,
        )
        if (index == 0) {
            path.moveTo(point.x, point.y)
        } else {
            path.lineTo(point.x, point.y)
        }
    }
    path.close()
    drawPath(path = path, color = color)
}

private fun characterContentDescription(
    character: PetType,
    state: PetPose,
    accessory: PetAccessory,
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
    val accessoryText = when (accessory) {
        PetAccessory.NONE -> ""
        PetAccessory.SLEEP_HAT -> "，戴着睡帽"
    }
    return "$pet，$stateText$accessoryText"
}

@Preview(showBackground = true, backgroundColor = 0xFF0E1118)
@Composable
private fun CharacterAvatarPreview() {
    SleepPetTheme {
        CharacterAvatar(
            character = PetType.CAT,
            state = PetPose.WAITING_WITH_PILLOW,
            accessory = PetAccessory.SLEEP_HAT,
            size = 128.dp,
        )
    }
}
