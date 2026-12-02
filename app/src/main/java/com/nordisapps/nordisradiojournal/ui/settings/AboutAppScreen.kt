package com.nordisapps.nordisradiojournal.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nordisapps.nordisradiojournal.BuildConfig
import com.nordisapps.nordisradiojournal.R

private const val REPO = "https://github.com/NordisApps/nordis-radio-journal"
private const val PRIVACY_URL = ""
private const val TELEGRAM_URL = ""

private data class AboutLink(
    val labelRes: Int,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun AboutScreen(
    onOpenLicenses: (() -> Unit)? = null
) {
    val uriHandler = LocalUriHandler.current

    val links = remember(onOpenLicenses) {
        buildList {
            if (PRIVACY_URL.isNotBlank())
            add(AboutLink(R.string.about_privacy, Icons.Default.PrivacyTip) { uriHandler.openUri(PRIVACY_URL) })
            add(AboutLink(R.string.about_github, Icons.Default.Code) { uriHandler.openUri(REPO) })
            if (TELEGRAM_URL.isNotBlank())
                add(AboutLink(R.string.about_telegram, Icons.AutoMirrored.Filled.Send) { uriHandler.openUri(TELEGRAM_URL) })
            add(AboutLink(R.string.about_license, Icons.Default.Description) { uriHandler.openUri("$REPO/blob/main/LICENSE") })
            add(AboutLink(R.string.about_eula, Icons.Default.Description) { uriHandler.openUri("$REPO/blob/main/EULA.md") })
            if (onOpenLicenses != null)
                add(AboutLink(R.string.about_oss_licenses, Icons.Default.Gavel) { onOpenLicenses() })
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Image(
            painter = painterResource(id = R.drawable.ic_launcher_playstore),
            contentDescription = null,
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Radio Journal",
            style = MaterialTheme.typography.headlineLarge
        )
        Text(
            text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "© 2026 Nordis",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.weight(5f))

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            links.forEach { link ->
                AssistChip(
                    onClick = link.onClick,
                    label = { Text(stringResource(link.labelRes)) },
                    leadingIcon = {
                        Icon(link.icon, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                )
            }
        }
    }
}