package com.switchcontrol.app.ui.screens.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.switchcontrol.app.BuildConfig
import com.switchcontrol.app.ui.components.AppLogo
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard

@Composable
fun AboutScreen(onBack: () -> Unit) {
    ScreenScaffold(title = "About", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            AppLogo(size = 88.dp)
            Text("SwitchControl", style = MaterialTheme.typography.headlineSmall)
            Text(
                "One Switch. More Independence.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Text(
                "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))

            SectionCard(title = "Privacy", icon = Icons.Rounded.Lock) {
                Text(
                    "Settings, favourites, emergency contact and the optional Home Assistant token are stored only in this app's private storage. Screen content is processed in memory. There is no analytics and no account.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "The only network requests are the ones you configure for Home Assistant. Calls and SMS are handed to Android's own telephony APIs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionCard(title = "Designed for independence", icon = Icons.Rounded.VolunteerActivism) {
                Text(
                    "SwitchControl is a single-switch accessibility app: large targets, strong focus cues, no time limits, no gestures required, and confirmations before consequential actions.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            SectionCard(title = "Built with", icon = Icons.Rounded.PhoneAndroid) {
                Text(
                    "Kotlin, Jetpack Compose and Material 3, Android accessibility APIs, DataStore and the Home Assistant REST API. No third-party SDKs.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            SectionCard(title = "Not a medical device") {
                Text(
                    "SwitchControl is an assistive tool, not a medical device, and it cannot contact emergency services by itself. For public emergencies, use your phone's emergency dialer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
