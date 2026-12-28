package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.AppTab
import com.example.ui.SmartRailwayViewModel
import com.example.ui.StationPickerTarget
import com.example.ui.components.HelplinesSheet
import com.example.ui.components.LanguageSelectorSheet
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.StationBoardSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.StationPickerSheet
import com.example.ui.screens.StatusScreen
import com.example.ui.screens.TatkalScreen
import com.example.ui.screens.TimetableScreen
import com.example.ui.screens.TrainsScreen
import com.example.ui.theme.SmartRailwayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as SmartRailwayApp).container

        setContent {
            val viewModel: SmartRailwayViewModel = viewModel(
                factory = SmartRailwayViewModel.Factory(appContainer.railwayRepository),
            )
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                com.example.data.local.AppThemeMode.LIGHT -> false
                com.example.data.local.AppThemeMode.DARK -> true
                com.example.data.local.AppThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            SmartRailwayTheme(darkTheme = darkTheme) {
                SmartRailwayRoot(viewModel = viewModel, themeMode = themeMode)
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: String,
    val testTag: String,
)

@Composable
private fun SmartRailwayRoot(
    viewModel: SmartRailwayViewModel,
    themeMode: com.example.data.local.AppThemeMode,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val recentRoutes by viewModel.recentRoutes.collectAsStateWithLifecycle()
    val savedPnrs by viewModel.savedPnrs.collectAsStateWithLifecycle()
    val favoriteNumbersList by viewModel.favoriteTrainNumbers.collectAsStateWithLifecycle()
    val favoriteNumbersSet = remember(favoriteNumbersList) { favoriteNumbersList.toSet() }
    val favoriteTrains = remember(favoriteNumbersList) {
        favoriteNumbersList.mapNotNull { num -> viewModel.allTrains.firstOrNull { it.number == num } }
    }

    val strings = remember(language) { stringsFor(language) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.userMessage) {
        val msg = uiState.userMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearUserMessage()
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        val destinations = remember(strings) {
            listOf(
                NavDestination(AppTab.HOME, Icons.Rounded.Home, Icons.Outlined.Home, strings.navHome, "nav_home"),
                NavDestination(AppTab.TRAINS, Icons.Rounded.Train, Icons.Outlined.Train, strings.navTrains, "nav_trains"),
                NavDestination(AppTab.STATUS, Icons.Rounded.ConfirmationNumber, Icons.Outlined.ConfirmationNumber, strings.navStatus, "nav_status"),
                NavDestination(AppTab.TATKAL, Icons.Rounded.Alarm, Icons.Outlined.Alarm, strings.navTatkal, "nav_tatkal"),
            )
        }

        val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            destinations.forEach { dest ->
                                val selected = uiState.activeTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(top = statusTopPadding),
                        ) {
                            Spacer(Modifier.weight(0.15f))
                            destinations.forEach { dest ->
                                val selected = uiState.activeTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                            Spacer(Modifier.weight(1f))
                        }
                        Spacer(Modifier.width(1.dp))
                    }

                    val contentBottomPadding = if (useRail) navBottomPadding else innerPadding.calculateBottomPadding()

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        val selectedTrain = uiState.selectedTrainForTimetable
                        if (selectedTrain != null) {
                            TimetableScreen(
                                train = selectedTrain,
                                language = language,
                                isFavorite = selectedTrain.number in favoriteNumbersSet,
                                onToggleFavorite = { viewModel.toggleFavoriteTrain(selectedTrain.number) },
                                onOpenStationBoard = { code -> viewModel.openStationBoard(code) },
                                onBack = { viewModel.closeTimetable() },
                                onSetTatkalReminder = { train -> viewModel.openAddReminder(train) },
                                topContentPadding = statusTopPadding,
                                bottomContentPadding = contentBottomPadding,
                            )
                        } else {
                            when (uiState.activeTab) {
                                AppTab.HOME -> {
                                    HomeScreen(
                                        language = language,
                                        fromStation = viewModel.findStation(uiState.fromStationCode),
                                        toStation = viewModel.findStation(uiState.toStationCode),
                                        recentRoutes = recentRoutes,
                                        favoriteTrains = favoriteTrains,
                                        popularRoutes = viewModel.popularRoutes,
                                        isLiveApiConfigured = viewModel.isLiveApiConfigured,
                                        findStation = viewModel::findStation,
                                        onPickFrom = { viewModel.openStationPicker(StationPickerTarget.FROM) },
                                        onPickTo = { viewModel.openStationPicker(StationPickerTarget.TO) },
                                        onSwapStations = viewModel::swapStations,
                                        onSearchTrains = { viewModel.searchRoute() },
                                        onOpenQuickRoute = { from, to -> viewModel.searchRoute(from, to) },
                                        onOpenFavoriteTrain = { train -> viewModel.openTimetable(train) },
                                        onOpenTimetableTab = {
                                            viewModel.clearRouteFilter()
                                            viewModel.selectTab(AppTab.TRAINS)
                                        },
                                        onOpenStatusSubTab = { sub -> viewModel.openStatusTab(sub) },
                                        onOpenTatkalTab = { viewModel.selectTab(AppTab.TATKAL) },
                                        onOpenLanguageSheet = { viewModel.setLanguageSheetVisible(true) },
                                        onOpenPrivacyDialog = { viewModel.setPrivacyDialogVisible(true) },
                                        onOpenHelplines = { viewModel.setHelplinesSheetVisible(true) },
                                        themeMode = themeMode,
                                        onCycleTheme = { viewModel.cycleThemeMode() },
                                        topContentPadding = statusTopPadding,
                                        bottomContentPadding = contentBottomPadding,
                                    )
                                }

                                AppTab.TRAINS -> {
                                    val routeResults = remember(
                                        uiState.fromStationCode,
                                        uiState.toStationCode,
                                        uiState.routeFilterActive,
                                    ) {
                                        viewModel.trainsForActiveRoute()
                                    }
                                    val queryResults = remember(uiState.trainSearchQuery) {
                                        viewModel.filteredTrains(uiState.trainSearchQuery)
                                    }
                                    TrainsScreen(
                                        language = language,
                                        searchQuery = uiState.trainSearchQuery,
                                        fromCode = uiState.fromStationCode,
                                        toCode = uiState.toStationCode,
                                        routeFilterActive = uiState.routeFilterActive,
                                        routeResults = routeResults,
                                        queryResults = queryResults,
                                        favoriteNumbers = favoriteNumbersSet,
                                        isLiveApiConfigured = viewModel.isLiveApiConfigured,
                                        onQueryChange = viewModel::updateTrainSearchQuery,
                                        onPickFrom = { viewModel.openStationPicker(StationPickerTarget.FROM) },
                                        onPickTo = { viewModel.openStationPicker(StationPickerTarget.TO) },
                                        onSwapStations = viewModel::swapStations,
                                        onApplyRouteFilter = { viewModel.searchRoute() },
                                        onClearRouteFilter = viewModel::clearRouteFilter,
                                        onSelectTrain = viewModel::openTimetable,
                                        onToggleFavorite = viewModel::toggleFavoriteTrain,
                                        topContentPadding = statusTopPadding,
                                        bottomContentPadding = contentBottomPadding,
                                    )
                                }

                                AppTab.STATUS -> {
                                    StatusScreen(
                                        activeSubTab = uiState.statusSubTab,
                                        isLiveApiConfigured = viewModel.isLiveApiConfigured,
                                        pnrInput = uiState.pnrInput,
                                        pnrNoteInput = uiState.pnrNoteInput,
                                        pnrValidationError = uiState.pnrValidationError,
                                        pnrLookupState = uiState.pnrLookupState,
                                        savedPnrs = savedPnrs,
                                        onPnrInputChange = viewModel::updatePnrInput,
                                        onPnrNoteChange = viewModel::updatePnrNoteInput,
                                        onCheckPnr = viewModel::checkPnr,
                                        onPreviewDemoPnr = viewModel::previewDemoPnrFormat,
                                        onPickSavedPnr = viewModel::pickSavedPnr,
                                        onDeleteSavedPnr = viewModel::deleteSavedPnr,
                                        liveTrainInput = uiState.liveTrainInput,
                                        liveStartDayOffset = uiState.liveStartDayOffset,
                                        liveValidationError = uiState.liveValidationError,
                                        liveLookupState = uiState.liveLookupState,
                                        livePreviewStopsTrain = uiState.livePreviewStopsTrain,
                                        quickPickTrains = viewModel.allTrains,
                                        onLiveTrainInputChange = viewModel::updateLiveTrainInput,
                                        onSelectStartDay = viewModel::selectLiveStartDay,
                                        onQuickPickLiveTrain = viewModel::quickPickLiveTrain,
                                        onCheckLiveStatus = viewModel::checkLiveStatus,
                                        onOpenTimetable = viewModel::openTimetable,
                                        onSelectSubTab = viewModel::selectStatusSubTab,
                                        topContentPadding = statusTopPadding,
                                        bottomContentPadding = contentBottomPadding,
                                    )
                                }

                                AppTab.TATKAL -> {
                                    TatkalScreen(
                                        reminders = reminders,
                                        allTrains = viewModel.allTrains,
                                        checkedChecklist = uiState.checkedReadinessIndices,
                                        showAddReminderDialog = uiState.showAddReminderDialog,
                                        prefillTrain = uiState.prefillReminderTrain,
                                        onOpenAddReminder = { viewModel.openAddReminder() },
                                        onCloseAddReminder = viewModel::closeAddReminder,
                                        onCreateReminder = viewModel::createTatkalReminder,
                                        onToggleReminder = viewModel::toggleReminder,
                                        onDeleteReminder = viewModel::deleteReminder,
                                        onToggleChecklistItem = viewModel::toggleChecklistItem,
                                        topContentPadding = statusTopPadding,
                                        bottomContentPadding = contentBottomPadding,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Modals
        val pickerTarget = uiState.stationPickerTarget
        if (pickerTarget != null) {
            val filteredStations = remember(uiState.stationSearchQuery) {
                viewModel.filteredStations(uiState.stationSearchQuery)
            }
            StationPickerSheet(
                target = pickerTarget,
                language = language,
                query = uiState.stationSearchQuery,
                stations = filteredStations,
                onQueryChange = viewModel::updateStationSearchQuery,
                onSelectStation = viewModel::selectStation,
                onDismiss = viewModel::closeStationPicker,
            )
        }

        if (uiState.showLanguageSheet) {
            LanguageSelectorSheet(
                selectedLanguage = language,
                onSelect = viewModel::setLanguage,
                onDismiss = { viewModel.setLanguageSheetVisible(false) },
            )
        }

        if (uiState.showPrivacyDialog) {
            PrivacyPolicyDialog(
                onDismiss = { viewModel.setPrivacyDialogVisible(false) },
            )
        }

        if (uiState.showHelplinesSheet) {
            HelplinesSheet(
                onDismiss = { viewModel.setHelplinesSheetVisible(false) },
            )
        }

        val boardCode = uiState.stationBoardCode
        if (boardCode != null) {
            val departures = remember(boardCode) {
                viewModel.departuresAtStation(boardCode)
            }
            StationBoardSheet(
                station = viewModel.findStation(boardCode),
                stationCode = boardCode,
                language = language,
                departures = departures,
                onSelectTrain = { train ->
                    viewModel.closeStationBoard()
                    viewModel.openTimetable(train)
                },
                onDismiss = { viewModel.closeStationBoard() },
            )
        }
    }
}
