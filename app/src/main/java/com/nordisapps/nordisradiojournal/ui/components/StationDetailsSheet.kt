package com.nordisapps.nordisradiojournal.ui.components

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.nordisapps.nordisradiojournal.R
import com.nordisapps.nordisradiojournal.data.Station

private fun String?.cleanOrNull(): String? =
    this?.trim()?.takeIf { it.isNotEmpty() && it != "-" }

@Composable
fun StationDetailsSheet(
    station: Station,
    categoryDisplayNames: Map<String, String>,
    onDismiss: () -> Unit
) {
    StationDetailsSheetContent(
        name = station.name ?: "",
        freq = station.freq ?: "",
        city = station.stationCity ?: "",
        coverage = station.coverage,
        mainCity = station.mainCity,
        location = station.location,
        category = station.category,
        categoryDisplayNames = categoryDisplayNames,
        ps = station.ps,
        rt = station.rt,
        hasIssues = station.hasIssues,
        onDismiss = onDismiss
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StationDetailsSheetContent(
    name: String,
    freq: String,
    city: String,
    coverage: List<String>?,
    mainCity: String?,
    location: String?,
    category: List<String>?,
    categoryDisplayNames: Map<String, String>,
    ps: String?,
    rt: String?,
    hasIssues: Boolean?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    val coverageText = coverage
        ?.takeIf { list -> list.any { !it.equals(mainCity, ignoreCase = true) } }
        ?.joinToString(", ")
        .cleanOrNull()
    val locationText = location.cleanOrNull()
    val categoryText = category?.joinToString(", ") { categoryDisplayNames[it] ?: it }
        .cleanOrNull()

    val rows = listOfNotNull(
        coverageText?.let { stringResource(R.string.station_coverage) to it },
        locationText?.let { stringResource(R.string.station_location) to it },
        categoryText?.let { stringResource(R.string.category) to it },
        ps.cleanOrNull()?.let { "PS" to it },
        rt.cleanOrNull()?.let { "RT" to it }
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        SelectionContainer {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp)
                    .navigationBarsPadding()
            ) {
                Text(name, style = MaterialTheme.typography.titleLarge)
                Text(
                    "$freq • $city",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (hasIssues == true) {
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.station_stream_issues),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                if (rows.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider()
                    rows.forEach { (label, value) ->
                        Column(Modifier.padding(top = 12.dp)) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(value, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                if (locationText != null) {
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = {
                            val uri = "geo:0,0?q=$locationText, $city".toUri()
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        },
                        contentPadding = ButtonDefaults.ButtonWithIconContentPadding
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize)
                        )
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text(stringResource(R.string.station_location))
                    }
                }
            }
        }
    }
}