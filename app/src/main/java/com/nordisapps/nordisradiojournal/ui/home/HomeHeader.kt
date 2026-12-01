package com.nordisapps.nordisradiojournal.ui.home

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nordisapps.nordisradiojournal.R
import java.time.LocalTime

@Composable
fun HomeHeader(
    isBirthday: Boolean,
    isChristmas: Boolean,
    modifier: Modifier = Modifier
) {
    val hour = remember { LocalTime.now().hour }
    val greetingRes = when {
        isBirthday -> R.string.greeting_birthday
        hour in 5..10 -> R.string.greeting_morning
        hour in 11..16 -> R.string.greeting_day
        hour in 17..22 -> R.string.greeting_evening
        else -> R.string.greeting_night
    }
    val emoji = when {
        isBirthday -> " 🎂"
        isChristmas -> " 🎄"
        greetingRes == R.string.greeting_night -> " 🌙"
        else -> " 👋"
    }

    Text(
        text = stringResource(greetingRes) + emoji,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    )
}