package com.aistra.hail.ui.components

import androidx.compose.foundation.basicMarquee
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow

@Composable
fun AppTexts(
    modifier: Modifier = Modifier,
    name: String,
    appearance: AppTextsAppearance,
    config: AppTextsConfig? = null,
) {
    val effectiveConfig = config ?: AppTextsConfig(style = MaterialTheme.typography.bodyLarge, marquee = true)
    val dimmed = appearance.grayscale && appearance.disabled
    val textColor =
        when {
            appearance.uninstalled -> MaterialTheme.colorScheme.error
            dimmed -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            else -> MaterialTheme.colorScheme.onSurface
        }

    Text(
        text = if (!appearance.grayscale && appearance.disabled) "❄️$name" else name,
        style = effectiveConfig.style,
        color = textColor,
        maxLines = 1,
        modifier = if (effectiveConfig.marquee) modifier.basicMarquee() else modifier,
        overflow = if (!effectiveConfig.marquee) TextOverflow.Ellipsis else TextOverflow.Clip,
    )
}
