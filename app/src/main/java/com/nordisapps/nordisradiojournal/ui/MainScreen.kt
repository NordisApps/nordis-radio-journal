package com.nordisapps.nordisradiojournal.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.media3.common.util.UnstableApi
import com.nordisapps.nordisradiojournal.data.model.Announcement
import com.nordisapps.nordisradiojournal.ui.home.AccountTab
import com.nordisapps.nordisradiojournal.ui.home.AnnouncementDetailSheet
import com.nordisapps.nordisradiojournal.ui.home.FavoritesTab
import com.nordisapps.nordisradiojournal.ui.home.HomeTab
import com.nordisapps.nordisradiojournal.ui.home.StationsTab
import com.nordisapps.nordisradiojournal.ui.theme.ThemeMode
import com.nordisapps.nordisradiojournal.viewmodel.AnnouncementsViewModel
import com.nordisapps.nordisradiojournal.viewmodel.FavouritesViewModel
import com.nordisapps.nordisradiojournal.viewmodel.PlayerViewModel
import com.nordisapps.nordisradiojournal.viewmodel.RadioFactsViewModel
import com.nordisapps.nordisradiojournal.viewmodel.RecentlyPlayedViewModel
import com.nordisapps.nordisradiojournal.viewmodel.StationsViewModel

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun MainScreen(
    playerViewModel: PlayerViewModel,
    stationsViewModel: StationsViewModel,
    recentlyPlayedViewModel: RecentlyPlayedViewModel,
    favouritesViewModel: FavouritesViewModel,
    announcementsViewModel: AnnouncementsViewModel,
    factsViewModel: RadioFactsViewModel,
    currentLanguage: String,
    selectedTab: Int,
    userPhotoUrl: String?,
    userName: String?,
    userEmail: String?,
    isAdmin: Boolean,
    bottomInset: Dp,
    onLanguageChange: (String) -> Unit,
    currentTheme: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onAdminPanelClick: () -> Unit,
    onPlayerSettingsClick: () -> Unit,
    onAboutClick: () -> Unit,
    isBirthday: Boolean,
    isChristmas: Boolean
) {
    val filters by stationsViewModel.filters.collectAsState()
    val filteredStations by stationsViewModel.filteredStations.collectAsState()
    val uiState by stationsViewModel.uiStateFlow.collectAsState()
    val favourites by favouritesViewModel.favouriteStations.collectAsState()
    val recentlyPlayed by recentlyPlayedViewModel.recentlyPlayedStations.collectAsState()
    val facts = factsViewModel.facts.collectAsState().value
    var selectedAnnouncement by remember { mutableStateOf<Announcement?>(null) }

    LaunchedEffect(currentLanguage) {
        announcementsViewModel.translateAnnouncements(currentLanguage)
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        AnimatedContent(
            modifier = Modifier.fillMaxSize(),
            targetState = selectedTab,
            transitionSpec = {
                (fadeIn(animationSpec = tween(200)) + slideInVertically(
                    animationSpec = tween(200),
                    initialOffsetY = { it / 8}
                )) togetherWith
                        fadeOut(animationSpec = tween(150))
            },
            label = "tab_transition"
        ) { tab ->
            when (tab) {
                0 -> {
                    HomeTab(
                        isLoading = uiState.isLoading,
                        facts = facts,
                        announcements = announcementsViewModel.announcements,
                        isTranslating = announcementsViewModel.isTranslating,
                        onFactsLoad = { factsViewModel.loadFacts() },
                        onAnnouncementClick = { selectedAnnouncement = it },
                        currentLanguage = currentLanguage,
                        recentlyPlayed = recentlyPlayed,
                        onStationClick = { station ->
                            playerViewModel.playStation(station) { recentlyPlayedViewModel.addStationToHistory(it) }
                        },
                        bottomInset = bottomInset,
                        isBirthday = isBirthday,
                        isChristmas = isChristmas
                    )
                }

                1 -> {
                    val availableCountries by stationsViewModel.availableCountries.collectAsState()
                    val citiesByCountry by stationsViewModel.citiesByCountry.collectAsState()
                    val availableCoverages by stationsViewModel.availableCoverages.collectAsState()

                    StationsTab(
                        searchQuery = filters.query,
                        selectedCountryKey = filters.country,
                        selectedCityKey = filters.city,
                        selectedCoverageKeys = filters.coverage,
                        selectedCategoryKeys = filters.category,
                        availableCountries = availableCountries,
                        availableCoverages = availableCoverages,
                        citiesByCountry = citiesByCountry,
                        filteredStations = filteredStations,
                        favourites = favourites,
                        onSearchQueryChange = { stationsViewModel.setSearchQuery(it) },
                        onCountrySelected = { stationsViewModel.setSelectedCountry(it) },
                        onCitySelected = { stationsViewModel.setSelectedCity(it) },
                        onCoverageSelected = { stationsViewModel.setSelectedCoverage(it) },
                        onFavouriteClick = { favouritesViewModel.toggleFavourite(it) },
                        onListenClick = { station ->
                            playerViewModel.playStation(station) { recentlyPlayedViewModel.addStationToHistory(it) }
                        },
                        onCategorySelected = { stationsViewModel.setSelectedCategory(it) },
                        bottomInset = bottomInset
                    )
                }

                2 -> {
                    FavoritesTab(
                        favourites = favourites,
                        onFavouriteClick = { favouritesViewModel.toggleFavourite(it) },
                        onStationClick = { station ->
                            playerViewModel.playStation(station) { recentlyPlayedViewModel.addStationToHistory(it) }
                        },
                        bottomInset = bottomInset
                    )
                }

                3 -> {
                    AccountTab(
                        userPhotoUrl = userPhotoUrl,
                        userName = userName,
                        userEmail = userEmail,
                        isAdmin = isAdmin,
                        currentLanguage = currentLanguage,
                        onLanguageChange = onLanguageChange,
                        currentTheme = currentTheme,
                        onThemeChange = onThemeChange,
                        onSignInClick = onSignInClick,
                        onSignOutClick = onSignOutClick,
                        onAdminPanelClick = onAdminPanelClick,
                        onPlayerClick = onPlayerSettingsClick,
                        onAboutClick = onAboutClick,
                        bottomInset = bottomInset
                    )
                }
            }
        }
    }

    selectedAnnouncement?.let { announcement ->
        AnnouncementDetailSheet(
            emoji = announcement.emoji,
            title = announcement.title,
            description = announcement.description,
            onDismiss = { selectedAnnouncement = null }
        )
    }
}