package com.sardonicus.tobaccocellar.ui.composables

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.IconToggleButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.Dp

@Composable
fun CustomCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    checkedIcon: Int,
    uncheckedIcon: Int,
    modifier: Modifier = Modifier,
    size: Dp = Dp.Unspecified,
    colors: IconToggleButtonColors = IconButtonDefaults.iconToggleButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    enabled: Boolean = true
) {
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
    IconToggleButton(
        checked = checked,
        onCheckedChange = { onCheckedChange?.invoke(it) },
        modifier = modifier.requiredSize(size),
        colors = colors,
        enabled = enabled,
        interactionSource = interactionSource
    ) {
        Icon(
            imageVector =
                if (checked) { ImageVector.vectorResource(id = checkedIcon) }
                else ImageVector.vectorResource(id = uncheckedIcon),
            contentDescription = null,
            modifier = Modifier
        )
    }
}