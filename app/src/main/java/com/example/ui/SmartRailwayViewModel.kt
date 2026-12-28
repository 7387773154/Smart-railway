package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppThemeMode
import com.example.data.local.RecentRouteEntity
import com.example.data.local.SavedPnrEntity
import com.example.data.local.TatkalReminderEntity
import com.example.data.model.LiveLookupState
import com.example.data.model.LiveTrainStatusResult
import com.example.data.model.PnrStatusResult
import com.example.data.model.RouteSearchResult
import com.example.data.model.Station
import com.example.data.model.TatkalClass
import com.example.data.model.Train
import com.example.data.repository.RailwayRepository
import com.example.i18n.AppLanguage
import com.example.notifications.TatkalTimeCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

enum class AppTab {
    HOME, TRAINS, STATUS, TATKAL
}

enum class StatusSubTab {
    PNR, LIVE
}

enum class StationPickerTarget {
    FROM, TO
}

data class RailwayUiState(
    val activeTab: AppTab = AppTab.HOME,
    val statusSubTab: StatusSubTab = StatusSubTab.PNR,
    val fromStationCode: String = "CSMT",
    val toStationCode: String = "PUNE",
    val routeFilterActive: Boolean = false,
    val trainSearchQuery: String = "",
    val stationPickerTarget: StationPickerTarget? = null,
    val stationSearchQuery: String = "",
    val selectedTrainForTimetable: Train? = null,
    val showLanguageSheet: Boolean = false,
    val showPrivacyDialog: Boolean = false,
    val showHelplinesSheet: Boolean = false,
    val stationBoardCode: String? = null,
    val showAddReminderDialog: Boolean = false,
    val prefillReminderTrain: Train? = null,

    // PNR state
    val pnrInput: String = "",
    val pnrNoteInput: String = "",
    val pnrLookupState: LiveLookupState<PnrStatusResult> = LiveLookupState.Idle,
    val pnrValidationError: Boolean = false,

    // Live status state
    val liveTrainInput: String = "12951",
    val liveStartDayOffset: Int = 0,
    val liveLookupState: LiveLookupState<LiveTrainStatusResult> = LiveLookupState.Idle,
    val liveValidationError: Boolean = false,
    val livePreviewStopsTrain: Train? = null,

    // Tatkal checklist state (session local)
    val checkedReadinessIndices: Set<Int> = emptySet(),
    val userMessage: String? = null,
)

class SmartRailwayViewModel(
    private val repository: RailwayRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RailwayUiState())
    val uiState: StateFlow<RailwayUiState> = _uiState.asStateFlow()

    val language: StateFlow<AppLanguage> = repository.languageFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppLanguage.ENGLISH,
    )

    val themeMode: StateFlow<AppThemeMode> = repository.themeModeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppThemeMode.LIGHT,
    )

    fun cycleThemeMode() {
        val next = themeMode.value.next()
        viewModelScope.launch {
            repository.setThemeMode(next)
        }
    }

    val reminders: StateFlow<List<TatkalReminderEntity>> = repository.remindersFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val recentRoutes: StateFlow<List<RecentRouteEntity>> = repository.recentRoutesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val savedPnrs: StateFlow<List<SavedPnrEntity>> = repository.savedPnrsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val favoriteTrainNumbers: StateFlow<List<String>> = repository.favoriteTrainNumbersFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun toggleFavoriteTrain(trainNumber: String) {
        val currentlyFav = trainNumber in favoriteTrainNumbers.value
        viewModelScope.launch {
            repository.setFavoriteTrain(trainNumber, !currentlyFav)
        }
    }

    fun openStationBoard(stationCode: String) {
        _uiState.update { it.copy(stationBoardCode = stationCode) }
    }

    fun closeStationBoard() {
        _uiState.update { it.copy(stationBoardCode = null) }
    }

    fun departuresAtStation(stationCode: String) = repository.departuresAtStation(stationCode)

    fun setHelplinesSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showHelplinesSheet = visible) }
    }

    val isLiveApiConfigured: Boolean
        get() = repository.isLiveApiConfigured

    val allTrains: List<Train>
        get() = repository.allTrains

    val popularRoutes: List<Pair<String, String>>
        get() = repository.popularRoutes

    fun findStation(code: String): Station? = repository.findStation(code)

    fun filteredStations(query: String): List<Station> = repository.filterStations(query)

    fun filteredTrains(query: String): List<Train> = repository.searchTrainsByQuery(query)

    fun trainsForActiveRoute(): List<RouteSearchResult> {
        val state = _uiState.value
        return repository.searchTrainsBetweenStations(state.fromStationCode, state.toStationCode)
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab, selectedTrainForTimetable = null) }
    }

    fun openStatusTab(subTab: StatusSubTab) {
        _uiState.update {
            it.copy(
                activeTab = AppTab.STATUS,
                statusSubTab = subTab,
                selectedTrainForTimetable = null,
            )
        }
    }

    fun selectStatusSubTab(subTab: StatusSubTab) {
        _uiState.update { it.copy(statusSubTab = subTab) }
    }

    fun openStationPicker(target: StationPickerTarget) {
        _uiState.update { it.copy(stationPickerTarget = target, stationSearchQuery = "") }
    }

    fun closeStationPicker() {
        _uiState.update { it.copy(stationPickerTarget = null, stationSearchQuery = "") }
    }

    fun updateStationSearchQuery(query: String) {
        _uiState.update { it.copy(stationSearchQuery = query) }
    }

    fun selectStation(code: String) {
        _uiState.update { current ->
            when (current.stationPickerTarget) {
                StationPickerTarget.FROM -> current.copy(
                    fromStationCode = code,
                    stationPickerTarget = null,
                    stationSearchQuery = "",
                )
                StationPickerTarget.TO -> current.copy(
                    toStationCode = code,
                    stationPickerTarget = null,
                    stationSearchQuery = "",
                )
                null -> current
            }
        }
    }

    fun swapStations() {
        _uiState.update {
            it.copy(fromStationCode = it.toStationCode, toStationCode = it.fromStationCode)
        }
    }

    fun searchRoute(fromCode: String? = null, toCode: String? = null) {
        val from = fromCode ?: _uiState.value.fromStationCode
        val to = toCode ?: _uiState.value.toStationCode
        _uiState.update {
            it.copy(
                fromStationCode = from,
                toStationCode = to,
                routeFilterActive = true,
                trainSearchQuery = "",
                activeTab = AppTab.TRAINS,
                selectedTrainForTimetable = null,
            )
        }
        viewModelScope.launch {
            repository.recordRecentRoute(from, to)
        }
    }

    fun clearRouteFilter() {
        _uiState.update { it.copy(routeFilterActive = false, trainSearchQuery = "") }
    }

    fun updateTrainSearchQuery(query: String) {
        _uiState.update {
            it.copy(
                trainSearchQuery = query,
                routeFilterActive = if (query.isNotBlank()) false else it.routeFilterActive,
            )
        }
    }

    fun openTimetable(train: Train) {
        _uiState.update { it.copy(selectedTrainForTimetable = train) }
    }

    fun closeTimetable() {
        _uiState.update { it.copy(selectedTrainForTimetable = null) }
    }

    fun setLanguageSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showLanguageSheet = visible) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setLanguage(language)
        }
        _uiState.update { it.copy(showLanguageSheet = false) }
    }

    fun setPrivacyDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showPrivacyDialog = visible) }
    }

    // PNR Actions
    fun updatePnrInput(value: String) {
        val digitsOnly = value.filter(Char::isDigit).take(10)
        _uiState.update {
            it.copy(
                pnrInput = digitsOnly,
                pnrValidationError = false,
            )
        }
    }

    fun updatePnrNoteInput(value: String) {
        _uiState.update { it.copy(pnrNoteInput = value.take(40)) }
    }

    fun checkPnr() {
        val pnr = _uiState.value.pnrInput.trim()
        if (pnr.length != 10 || !pnr.all(Char::isDigit)) {
            _uiState.update { it.copy(pnrValidationError = true) }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    pnrValidationError = false,
                    pnrLookupState = LiveLookupState.Loading,
                )
            }
            repository.savePnrLabel(pnr, _uiState.value.pnrNoteInput)
            val result = repository.checkPnrStatus(pnr)
            _uiState.update { it.copy(pnrLookupState = result) }
        }
    }

    fun previewDemoPnrFormat() {
        val pnr = _uiState.value.pnrInput.ifBlank { "0000000000" }
        _uiState.update {
            it.copy(
                pnrLookupState = LiveLookupState.Success(
                    repository.buildIllustrativePnrSampleFormat(pnr),
                ),
            )
        }
    }

    fun pickSavedPnr(entity: SavedPnrEntity) {
        _uiState.update {
            it.copy(
                pnrInput = entity.pnrNumber,
                pnrNoteInput = entity.label,
                pnrValidationError = false,
            )
        }
    }

    fun deleteSavedPnr(pnr: String) {
        viewModelScope.launch {
            repository.deleteSavedPnr(pnr)
        }
    }

    // Live Train Status Actions
    fun updateLiveTrainInput(value: String) {
        val digitsOnly = value.filter(Char::isDigit).take(5)
        _uiState.update {
            it.copy(
                liveTrainInput = digitsOnly,
                liveValidationError = false,
            )
        }
    }

    fun selectLiveStartDay(offset: Int) {
        _uiState.update { it.copy(liveStartDayOffset = offset) }
    }

    fun quickPickLiveTrain(train: Train) {
        _uiState.update {
            it.copy(
                liveTrainInput = train.number,
                liveValidationError = false,
                livePreviewStopsTrain = train,
            )
        }
    }

    fun checkLiveStatus(dayLabel: String) {
        val number = _uiState.value.liveTrainInput.trim()
        if (number.length != 5 || !number.all(Char::isDigit)) {
            _uiState.update { it.copy(liveValidationError = true) }
            return
        }
        val matchingTrain = repository.allTrains.firstOrNull { it.number == number }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    liveValidationError = false,
                    liveLookupState = LiveLookupState.Loading,
                    livePreviewStopsTrain = matchingTrain,
                )
            }
            val result = repository.checkLiveTrainStatus(
                trainNumber = number,
                startDayOffset = _uiState.value.liveStartDayOffset,
                journeyDateLabel = dayLabel,
            )
            _uiState.update { it.copy(liveLookupState = result) }
        }
    }

    // Tatkal Reminder Actions
    fun openAddReminder(prefillTrain: Train? = null) {
        _uiState.update {
            it.copy(
                showAddReminderDialog = true,
                prefillReminderTrain = prefillTrain,
            )
        }
    }

    fun closeAddReminder() {
        _uiState.update {
            it.copy(showAddReminderDialog = false, prefillReminderTrain = null)
        }
    }

    fun createTatkalReminder(
        train: Train,
        tatkalClass: TatkalClass,
        daysAhead: Int,
        leadMinutes: Int,
        successMessage: String,
    ) {
        val istZone = TimeZone.getTimeZone("Asia/Kolkata")
        val journeyCal = Calendar.getInstance(istZone).apply {
            add(Calendar.DAY_OF_YEAR, daysAhead.coerceAtLeast(1))
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val windowOpenMillis = TatkalTimeCalculator.calculateWindowOpenMillis(
            journeyDateMillis = journeyCal.timeInMillis,
            isAcClass = tatkalClass == TatkalClass.AC,
        )
        val rawTrigger = windowOpenMillis - (leadMinutes * 60_000L)
        val now = System.currentTimeMillis()
        // If today's selected lead time already passed for T-1, ensure we never schedule in the past
        val safeTrigger = if (rawTrigger <= now) now + 60_000L else rawTrigger

        val entity = TatkalReminderEntity(
            trainNumber = train.number,
            trainName = train.name,
            fromCode = train.fromCode,
            toCode = train.toCode,
            tatkalClassCode = tatkalClass.code,
            journeyDateMillis = journeyCal.timeInMillis,
            leadMinutes = leadMinutes,
            triggerAtMillis = safeTrigger,
            isEnabled = true,
        )

        viewModelScope.launch {
            repository.addReminder(entity)
            _uiState.update {
                it.copy(
                    showAddReminderDialog = false,
                    prefillReminderTrain = null,
                    activeTab = AppTab.TATKAL,
                    userMessage = successMessage,
                )
            }
        }
    }

    fun toggleReminder(reminder: TatkalReminderEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleReminder(reminder, enabled)
        }
    }

    fun deleteReminder(reminderId: Int) {
        viewModelScope.launch {
            repository.deleteReminder(reminderId)
        }
    }

    fun toggleChecklistItem(index: Int) {
        _uiState.update { current ->
            val updated = current.checkedReadinessIndices.toMutableSet()
            if (!updated.add(index)) updated.remove(index)
            current.copy(checkedReadinessIndices = updated)
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }

    class Factory(private val repository: RailwayRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SmartRailwayViewModel(repository) as T
        }
    }
}
