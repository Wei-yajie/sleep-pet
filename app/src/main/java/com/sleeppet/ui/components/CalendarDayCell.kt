package com.sleeppet.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sleeppet.ui.theme.FlowerCenter
import com.sleeppet.ui.theme.FlowerPetal
import com.sleeppet.ui.theme.SleepPetShapes
import com.sleeppet.ui.theme.SleepPetTheme
import com.sleeppet.ui.theme.SleepPetSpacing

@Composable
fun CalendarDayCell(
    dayLabel: String,
    modifier: Modifier = Modifier,
    weekdayLabel: String? = null,
    hasFlower: Boolean = false,
    isCurrentDate: Boolean = false,
    isOutsideMonth: Boolean = false,
) {
    val alpha = if (isOutsideMonth) 0.46f else 1f
    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .semantics {
                contentDescription = buildString {
                    if (weekdayLabel != null) {
                        append(weekdayLabel)
                        append(" ")
                    }
                    append(dayLabel)
                    if (hasFlower) append("，有小红花")
                    if (isCurrentDate) append("，今天")
                }
            },
        shape = SleepPetShapes.Small,
        color = if (isCurrentDate) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isCurrentDate) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.68f)
            },
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(SleepPetSpacing.Small),
        ) {
            Column(
                modifier = Modifier.align(Alignment.TopStart),
            ) {
                if (weekdayLabel != null) {
                    Text(
                        text = weekdayLabel,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Text(
                    text = dayLabel,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (hasFlower) {
                FlowerMark(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(22.dp),
                )
            } else {
                Spacer(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(22.dp),
                )
            }
        }
    }
}

@Composable
fun FlowerMark(
    modifier: Modifier = Modifier,
    petalColor: Color = FlowerPetal,
    centerColor: Color = FlowerCenter,
    contentDescription: String = "小红花",
) {
    Canvas(
        modifier = modifier.semantics {
            this.contentDescription = contentDescription
        },
    ) {
        drawFlower(petalColor = petalColor, centerColor = centerColor)
    }
}

fun DrawScope.drawFlower(
    petalColor: Color,
    centerColor: Color,
) {
    val radius = size.minDimension / 2f
    val center = Offset(size.width / 2f, size.height / 2f)
    val petalRadius = radius * 0.34f
    val distance = radius * 0.42f
    repeat(5) { index ->
        rotate(degrees = index * 72f, pivot = center) {
            drawCircle(
                color = petalColor,
                radius = petalRadius,
                center = Offset(center.x, center.y - distance),
            )
        }
    }
    drawCircle(
        color = centerColor,
        radius = radius * 0.24f,
        center = center,
    )
}

@Preview(showBackground = true)
@Composable
private fun CalendarDayCellPreview() {
    SleepPetTheme {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(SleepPetSpacing.Large),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(SleepPetSpacing.Small),
        ) {
            CalendarDayCell(
                dayLabel = "10",
                weekdayLabel = "周五",
                hasFlower = true,
                isCurrentDate = true,
                modifier = Modifier.size(82.dp),
            )
            CalendarDayCell(
                dayLabel = "11",
                weekdayLabel = "周六",
                modifier = Modifier.size(82.dp),
            )
        }
    }
}
