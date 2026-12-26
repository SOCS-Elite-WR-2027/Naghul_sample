package com.switchcontrol.app.ui.components

import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Adds a visible focus outline for keyboard, D-pad and switch users.
 *
 * Compose's ripple only reacts to press, so without this a focused control is
 * invisible. The outline is drawn in addition to the component's own border.
 */
@Composable
fun Modifier.focusRing(
    shape: Shape,
    width: Dp = 2.dp,
    color: Color = MaterialTheme.colorScheme.primary
): Modifier {
    var focused by remember { mutableStateOf(false) }
    return this
        .onFocusChanged { focused = it.isFocused }
        .then(if (focused) Modifier.border(width, color, shape) else Modifier)
}
