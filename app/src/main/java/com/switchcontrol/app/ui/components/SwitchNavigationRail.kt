package com.switchcontrol.app.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.switchcontrol.app.navigation.Route
import com.switchcontrol.app.navigation.TopLevelDestination
import com.switchcontrol.app.navigation.TopLevelDestinations
import com.switchcontrol.app.ui.theme.Elevation
import com.switchcontrol.app.ui.theme.Radius
import com.switchcontrol.app.ui.theme.Sizes
import com.switchcontrol.app.ui.theme.Spacing

private val RailWidth = 104.dp

/**
 * Persistent side navigation for tablets, unfolded foldables and desktop
 * windows. Every entry is a large target with a clear selected indicator and a
 * visible focus ring, so it works with touch, a keyboard and switch users.
 *
 * The rail is intentionally outside the in-app scanner's item list: it never
 * becomes a scan target and never consumes switch key events, so automatic
 * scanning on the screen keeps running undisturbed.
 */
@Composable
fun SwitchNavigationRail(
    selectedRoute: String?,
    onNavigate: (Route) -> Unit,
    modifier: Modifier = Modifier,
    destinations: List<TopLevelDestination> = TopLevelDestinations
) {
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .width(RailWidth),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = Elevation.none
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            AppLogo(size = 44.dp, modifier = Modifier.padding(bottom = Spacing.md))
            destinations.forEach { destination ->
                NavigationRailEntry(
                    destination = destination,
                    selected = destination.route.path == selectedRoute,
                    onClick = { onNavigate(destination.route) }
                )
            }
        }
    }
}

@Composable
private fun NavigationRailEntry(
    destination: TopLevelDestination,
    selected: Boolean,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(Radius.md)
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.sm)
            .heightIn(min = Sizes.minTouchTarget)
            .onFocusChanged { focused = it.isFocused }
            .then(
                if (focused) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape)
                else Modifier
            )
            .semantics {
                if (selected) stateDescription = "Selected"
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = destination.icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.height(Spacing.xxs))
            Text(
                text = destination.label,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
