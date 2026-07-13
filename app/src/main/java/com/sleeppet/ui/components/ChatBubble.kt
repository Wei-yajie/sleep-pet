package com.sleeppet.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sleeppet.ui.theme.SleepPetShapes
import com.sleeppet.ui.theme.SleepPetTheme
import com.sleeppet.ui.theme.SleepPetSpacing

enum class ChatBubbleSide {
    PET,
    USER,
}

@Composable
fun SleepPetChatBubble(
    text: String,
    side: ChatBubbleSide,
    modifier: Modifier = Modifier,
) {
    val isUser = side == ChatBubbleSide.USER
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 292.dp),
            shape = SleepPetShapes.Large,
            color = if (isUser) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
        ) {
            Text(
                text = text,
                modifier = Modifier.padding(
                    horizontal = SleepPetSpacing.Large,
                    vertical = SleepPetSpacing.Medium,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatBubblePreview() {
    SleepPetTheme {
        Box(modifier = Modifier.padding(SleepPetSpacing.Large)) {
            androidx.compose.foundation.layout.Column(
                verticalArrangement = Arrangement.spacedBy(SleepPetSpacing.Medium),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SleepPetChatBubble(text = "我们聊两句就睡。", side = ChatBubbleSide.PET)
                SleepPetChatBubble(text = "我有点焦虑。", side = ChatBubbleSide.USER)
            }
        }
    }
}
