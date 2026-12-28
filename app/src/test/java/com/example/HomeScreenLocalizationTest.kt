package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.example.data.local.AppThemeMode
import com.example.data.local.RailwayReferenceCatalog
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.SmartRailwayTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeScreenLocalizationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun renderHome(language: AppLanguage) {
        val strings = stringsFor(language)
        composeRule.setContent {
            SmartRailwayTheme(darkTheme = false) {
                CompositionLocalProvider(LocalAppStrings provides strings) {
                    HomeScreen(
                        language = language,
                        fromStation = RailwayReferenceCatalog.findStation("CSMT"),
                        toStation = RailwayReferenceCatalog.findStation("PUNE"),
                        recentRoutes = emptyList(),
                        favoriteTrains = emptyList(),
                        popularRoutes = RailwayReferenceCatalog.popularRoutes,
                        isLiveApiConfigured = false,
                        findStation = RailwayReferenceCatalog::findStation,
                        onPickFrom = {},
                        onPickTo = {},
                        onSwapStations = {},
                        onSearchTrains = {},
                        onOpenQuickRoute = { _, _ -> },
                        onOpenFavoriteTrain = {},
                        onOpenTimetableTab = {},
                        onOpenStatusSubTab = {},
                        onOpenTatkalTab = {},
                        onOpenLanguageSheet = {},
                        onOpenPrivacyDialog = {},
                        onOpenHelplines = {},
                        themeMode = AppThemeMode.LIGHT,
                        onCycleTheme = {},
                        topContentPadding = 0.dp,
                        bottomContentPadding = 0.dp,
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `home screen renders key controls in English`() {
        renderHome(AppLanguage.ENGLISH)
        composeRule.onNodeWithText("Smart Railway").assertIsDisplayed()
        composeRule.onNodeWithTag("home_search_trains_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_swap_stations_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_language_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_theme_button").assertIsDisplayed()
    }

    @Test
    fun `home screen renders localized Hindi search action`() {
        val strings = stringsFor(AppLanguage.HINDI)
        renderHome(AppLanguage.HINDI)
        composeRule.onNodeWithText(strings.searchTrainsAction).assertIsDisplayed()
    }

    @Test
    fun `home screen renders localized Marathi search action`() {
        val strings = stringsFor(AppLanguage.MARATHI)
        renderHome(AppLanguage.MARATHI)
        composeRule.onNodeWithText(strings.searchTrainsAction).assertIsDisplayed()
    }
}
