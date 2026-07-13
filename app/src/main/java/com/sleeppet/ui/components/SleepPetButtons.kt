package com.sleeppet.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sleeppet.ui.theme.SleepPetShapes
import com.sleeppet.ui.theme.SleepPetTheme
import com.sleeppet.ui.theme.SleepPetSpacing

@Composable
fun SleepPetPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        enabled = enabled,
        shape = SleepPetShapes.Medium,
        contentPadding = PaddingValues(
            horizontal = SleepPetSpacing.XLarge,
            vertical = SleepPetSpacing.Medium,
        ),
    ) {
        Text(text = text)
    }
}

@Composable
fun SleepPetSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        enabled = enabled,
        shape = SleepPetShapes.Medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        contentPadding = PaddingValues(
            horizontal = SleepPetSpacing.XLarge,
            vertical = SleepPetSpacing.Medium,
        ),
    ) {
        Text(text = text)
    }
}

@Composable
fun SleepPetTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 44.dp),
        enabled = enabled,
        shape = SleepPetShapes.Medium,
        contentPadding = PaddingValues(
            horizontal = SleepPetSpacing.Large,
            vertical = SleepPetSpacing.Small,
        ),
    ) {
        Text(text = text)
    }
}

@Preview(showBackground = true)
@Composable
private fun SleepPetButtonsPreview() {
    SleepPetTheme {
        androidx.compose.foundation.layout.Row(
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(SleepPetSpacing.Small),
        ) {
            SleepPetPrimaryButton(text = "我陪你", onClick = {})
            SleepPetSecondaryButton(text = "稍后", onClick = {})
            SleepPetTextButton(text = "取消", onClick = {})
        }
    }
}
