package com.switchcontrol.app.ui.screens.splash

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.switchcontrol.app.ui.components.AppLogo
import com.switchcontrol.app.ui.theme.LocalReducedMotion
import kotlinx.coroutines.delay

/**
 * Branded splash. It waits for the persisted settings to load before deciding
 * whether the user still needs onboarding, so the first frame is never wrong.
 */
@Composable
fun SplashScreen(
    ready: Boolean,
    onboardingCompleted: Boolean,
    onFinished: (goToOnboarding: Boolean) -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    val reducedMotion = LocalReducedMotion.current
    val motionSpec: AnimationSpec<Float> = if (reducedMotion) snap() else tween(600)
    val alpha by animateFloatAsState(if (visible) 1f else 0f, motionSpec, label = "splashAlpha")
    val scale by animateFloatAsState(if (visible) 1f else 0.85f, motionSpec, label = "splashScale")

    LaunchedEffect(Unit) { visible = true }

    LaunchedEffect(ready) {
        if (!ready) return@LaunchedEffect
        delay(900)
        onFinished(!onboardingCompleted)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .alpha(alpha)
                .scale(scale),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AppLogo(size = 104.dp)
            Spacer(Modifier.height(24.dp))
            Text(
                text = "SwitchControl",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "One Switch. More Independence.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(40.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                strokeWidth = 3.dp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
