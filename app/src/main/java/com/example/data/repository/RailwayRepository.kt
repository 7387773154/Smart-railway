package com.example.data.repository

import com.example.data.local.AppPreferences
import com.example.data.local.AppThemeMode
import com.example.data.local.FavoriteTrainDao
import com.example.data.local.FavoriteTrainEntity
import com.example.data.local.RailwayReferenceCatalog
import com.example.data.local.RecentRouteDao
import com.example.data.local.RecentRouteEntity
import com.example.data.local.SavedPnrDao
import com.example.data.local.SavedPnrEntity
import com.example.data.local.TatkalReminderDao
import com.example.data.local.TatkalReminderEntity
import com.example.data.model.LiveLookupState
import com.example.data.model.LiveTrainStatusResult
import com.example.data.model.PnrPassengerRow
import com.example.data.model.PnrStatusResult
import com.example.data.model.RouteSearchResult
import com.example.data.model.Station
import com.example.data.model.Train
import com.example.data.remote.RailwayApiConfig
import com.example.data.remote.RailwayApiService
import com.example.i18n.AppLanguage
import com.example.notifications.TatkalAlarmScheduler
import kotlinx.coroutines.flow.Flow

class RailwayRepository(
    private val reminderDao: TatkalReminderDao,
    private val recentRouteDao: RecentRouteDao,
    private val savedPnrDao: SavedPnrDao,
    private val favoriteTrainDao: FavoriteTrainDao,
    private val preferences: AppPreferences,
    private val alarmScheduler: TatkalAlarmScheduler,
    private val apiService: RailwayApiService? = RailwayApiConfig.createService(),
) {
    val isLiveApiConfigured: Boolean
        get() = RailwayApiConfig.isConfigured && apiService != null

    val allStations: List<Station> = RailwayReferenceCatalog.stations
    val allTrains: List<Train> = RailwayReferenceCatalog.trains
    val popularRoutes: List<Pair<String, String>> = RailwayReferenceCatalog.popularRoutes

    val languageFlow: Flow<AppLanguage> = preferences.languageFlow
    val remindersFlow: Flow<List<TatkalReminderEntity>> = reminderDao.observeAll()
    val recentRoutesFlow: Flow<List<RecentRouteEntity>> = recentRouteDao.observeRecent()
    val savedPnrsFlow: Flow<List<SavedPnrEntity>> = savedPnrDao.observeAll()
    val favoriteTrainNumbersFlow: Flow<List<String>> = favoriteTrainDao.observeNumbers()

    suspend fun setFavoriteTrain(trainNumber: String, favorite: Boolean) {
        if (favorite) {
            favoriteTrainDao.upsert(FavoriteTrainEntity(trainNumber = trainNumber))
        } else {
            favoriteTrainDao.delete(trainNumber)
        }
    }

    fun departuresAtStation(stationCode: String): List<Pair<Train, com.example.data.model.TrainStop>> {
        val matches = allTrains.mapNotNull { train ->
            val stop = train.stopAt(stationCode)
            if (stop != null) train to stop else null
        }
        return matches.sortedBy { (_, stop) ->
            val time = if (stop.departureTime == "Destination") stop.arrivalTime else stop.departureTime
            time
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        preferences.setLanguage(language)
    }

    val themeModeFlow: Flow<AppThemeMode> = preferences.themeModeFlow

    suspend fun setThemeMode(mode: AppThemeMode) {
        preferences.setThemeMode(mode)
    }

    fun findStation(code: String): Station? = RailwayReferenceCatalog.findStation(code)

    fun filterStations(query: String): List<Station> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return allStations
        return allStations.filter {
            it.code.contains(trimmed, ignoreCase = true) ||
                it.nameEn.contains(trimmed, ignoreCase = true) ||
                it.nameHi.contains(trimmed, ignoreCase = true) ||
                it.nameMr.contains(trimmed, ignoreCase = true) ||
                it.cityEn.contains(trimmed, ignoreCase = true) ||
                it.stateEn.contains(trimmed, ignoreCase = true)
        }
    }

    fun searchTrainsByQuery(query: String): List<Train> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return allTrains
        return allTrains.filter {
            it.number.contains(trimmed, ignoreCase = true) ||
                it.name.contains(trimmed, ignoreCase = true) ||
                it.fromCode.contains(trimmed, ignoreCase = true) ||
                it.toCode.contains(trimmed, ignoreCase = true)
        }
    }

    fun searchTrainsBetweenStations(fromCode: String, toCode: String): List<RouteSearchResult> {
        if (fromCode.isBlank() || toCode.isBlank()) return emptyList()
        return allTrains.mapNotNull { train ->
            val fromIdx = train.stops.indexOfFirst { it.stationCode.equals(fromCode, ignoreCase = true) }
            val toIdx = train.stops.indexOfFirst { it.stationCode.equals(toCode, ignoreCase = true) }
            if (fromIdx >= 0 && toIdx > fromIdx) {
                val startStop = train.stops[fromIdx]
                val endStop = train.stops[toIdx]
                RouteSearchResult(
                    train = train,
                    boardingStop = startStop,
                    destinationStop = endStop,
                    segmentDistanceKm = (endStop.distanceKm - startStop.distanceKm).coerceAtLeast(0),
                )
            } else {
                null
            }
        }
    }

    suspend fun recordRecentRoute(fromCode: String, toCode: String) {
        if (fromCode == toCode || fromCode.isBlank() || toCode.isBlank()) return
        recentRouteDao.upsert(
            RecentRouteEntity(
                routeKey = "${fromCode.uppercase()}_${toCode.uppercase()}",
                fromCode = fromCode.uppercase(),
                toCode = toCode.uppercase(),
                searchedAtMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun addReminder(reminder: TatkalReminderEntity): Long {
        val newId = reminderDao.insert(reminder).toInt()
        alarmScheduler.schedule(reminder.copy(id = newId))
        return newId.toLong()
    }

    suspend fun toggleReminder(reminder: TatkalReminderEntity, enabled: Boolean) {
        reminderDao.setEnabled(reminder.id, enabled)
        if (enabled) {
            alarmScheduler.schedule(reminder.copy(isEnabled = true))
        } else {
            alarmScheduler.cancel(reminder.id)
        }
    }

    suspend fun deleteReminder(reminderId: Int) {
        alarmScheduler.cancel(reminderId)
        reminderDao.deleteById(reminderId)
    }

    suspend fun savePnrLabel(pnr: String, label: String) {
        if (pnr.length == 10 && pnr.all(Char::isDigit)) {
            savedPnrDao.upsert(
                SavedPnrEntity(
                    pnrNumber = pnr,
                    label = label.trim().ifEmpty { "Saved PNR" },
                    checkedAtMillis = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun deleteSavedPnr(pnr: String) {
        savedPnrDao.delete(pnr)
    }

    /**
     * Checks live PNR status ONLY via an authorized configured API.
     * Never fabricates or returns fake live PNR results when unconfigured.
     */
    suspend fun checkPnrStatus(pnr: String): LiveLookupState<PnrStatusResult> {
        val cleanPnr = pnr.trim()
        if (cleanPnr.length != 10 || !cleanPnr.all(Char::isDigit)) {
            return LiveLookupState.Error("Please enter a valid 10-digit numeric PNR.")
        }
        val service = apiService
        if (!isLiveApiConfigured || service == null) {
            return LiveLookupState.ApiNotConfigured(
                "Authorized Railway API key is not configured. Use the official Indian Railways portal below for live PNR status.",
            )
        }
        return try {
            val response = service.getPnrStatus(RailwayApiConfig.apiKey, cleanPnr)
            val rows = response.passengers.orEmpty().mapIndexed { idx, p ->
                PnrPassengerRow(
                    passengerNumber = p.number ?: (idx + 1),
                    bookingStatus = p.bookingStatus ?: "—",
                    currentStatus = p.currentStatus ?: "—",
                    coachBerth = listOfNotNull(p.coach, p.berth).joinToString(" / ").ifBlank { "—" },
                )
            }
            LiveLookupState.Success(
                PnrStatusResult(
                    pnrNumber = response.pnrNumber ?: cleanPnr,
                    trainNumber = response.trainNumber ?: "—",
                    trainName = response.trainName ?: "—",
                    fromCode = response.fromStation ?: "—",
                    toCode = response.toStation ?: "—",
                    journeyDate = response.dateOfJourney ?: "—",
                    travelClass = response.travelClass ?: "—",
                    chartStatus = if (response.chartPrepared == true) "Chart Prepared" else "Chart Not Prepared",
                    passengers = rows,
                    isDemoSample = false,
                    fetchedAtLabel = "Live API",
                ),
            )
        } catch (e: Exception) {
            LiveLookupState.Error(e.localizedMessage ?: "Unable to reach authorized PNR API.")
        }
    }

    /**
     * Checks live train running status ONLY via an authorized configured API.
     * Never generates fake live delays or fake train positions.
     */
    suspend fun checkLiveTrainStatus(
        trainNumber: String,
        startDayOffset: Int,
        journeyDateLabel: String,
    ): LiveLookupState<LiveTrainStatusResult> {
        val cleanTrain = trainNumber.trim()
        if (cleanTrain.length != 5 || !cleanTrain.all(Char::isDigit)) {
            return LiveLookupState.Error("Please enter a valid 5-digit train number.")
        }
        val service = apiService
        if (!isLiveApiConfigured || service == null) {
            return LiveLookupState.ApiNotConfigured(
                "Authorized live-running API key is not configured. Open official NTES below for real-time train position.",
            )
        }
        return try {
            val response = service.getLiveTrainStatus(RailwayApiConfig.apiKey, cleanTrain, startDayOffset)
            LiveLookupState.Success(
                LiveTrainStatusResult(
                    trainNumber = response.trainNumber ?: cleanTrain,
                    trainName = response.trainName ?: "Train $cleanTrain",
                    journeyDateLabel = journeyDateLabel,
                    currentStationCode = response.currentStationCode ?: "—",
                    currentStationName = response.currentStationName ?: "—",
                    delayMinutes = response.delayMinutes ?: 0,
                    statusNote = response.message ?: "Reported by authorized API",
                    updatedAtLabel = response.updatedAt ?: "Just now",
                    isLiveAuthorizedData = true,
                ),
            )
        } catch (e: Exception) {
            LiveLookupState.Error(e.localizedMessage ?: "Unable to reach authorized Live Status API.")
        }
    }

    /**
     * Strictly labeled illustrative layout sample (NOT real passenger/PNR data) shown ONLY when the user
     * explicitly taps "Preview Sample Format".
     */
    fun buildIllustrativePnrSampleFormat(pnr: String): PnrStatusResult = PnrStatusResult(
        pnrNumber = pnr.ifBlank { "0000000000" },
        trainNumber = "12951",
        trainName = "Mumbai Tejas Rajdhani Express",
        fromCode = "MMCT",
        toCode = "NDLS",
        journeyDate = "Sample Date (Demo)",
        travelClass = "3A",
        chartStatus = "Sample Format — Not Real",
        passengers = listOf(
            PnrPassengerRow(1, "SAMPLE / 01", "DEMO FORMAT", "Coach —"),
            PnrPassengerRow(2, "SAMPLE / 02", "DEMO FORMAT", "Coach —"),
        ),
        isDemoSample = true,
        fetchedAtLabel = "UI Format Preview",
    )
}
