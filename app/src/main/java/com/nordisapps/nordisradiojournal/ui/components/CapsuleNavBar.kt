package com.nordisapps.nordisradiojournal.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.nordisapps.nordisradiojournal.R

@Composable
fun CapsuleNavBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val labels = listOf(
        R.string.nav_home, R.string.nav_stations,
        R.string.nav_favorites, R.string.nav_account
    )
    val icons = listOf(
        Icons.Filled.Home to Icons.Outlined.Home,
        Icons.Filled.Radio to Icons.Outlined.Radio,
        Icons.Filled.Favorite to Icons.Outlined.FavoriteBorder,
        Icons.Filled.AccountCircle to Icons.Outlined.AccountCircle
    )

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 3.dp,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            labels.forEachIndexed { index, labelRes ->
                val selected = selectedTab == index
                val bg by animateColorAsState(
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else Color.Transparent,
                    label = "tabBg"
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(bg)
                        .clickable(role = Role.Tab) { onTabSelected(index) }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .animateContentSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (selected) icons[index].first else icons[index].second,
                        contentDescription = if (selected) null else stringResource(labelRes)
                    )
                    AnimatedVisibility(visible = selected) {
                        Text(
                            text = stringResource(labelRes),
                            modifier = Modifier.padding(start = 8.dp),
                            maxLines = 1,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}