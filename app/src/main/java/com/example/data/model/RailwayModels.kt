package com.example.data.model

enum class TrainCategory(val labelEn: String, val labelHi: String, val labelMr: String) {
    VANDE_BHARAT("Vande Bharat", "वंदे भारत", "वंदे भारत"),
    RAJDHANI("Rajdhani", "राजधानी", "राजधानी"),
    SHATABDI("Shatabdi", "शताब्दी", "शताब्दी"),
    DURONTO("Duronto", "दुरंतो", "दुरंतो"),
    SUPERFAST("Superfast", "सुपरफास्ट", "सुपरफास्ट"),
    EXPRESS("Express", "एक्सप्रेस", "एक्सप्रेस"),
    MAIL("Mail / Exp", "मेल / एक्सप्रेस", "मेल / एक्सप्रेस"),
}

enum class TatkalClass(val code: String, val openHourIst: Int, val openMinuteIst: Int) {
    AC("AC", 10, 0),
    NON_AC("SL", 11, 0),
}

enum class RunningDay(val shortEn: String) {
    MON("Mon"), TUE("Tue"), WED("Wed"), THU("Thu"), FRI("Fri"), SAT("Sat"), SUN("Sun"),
}

data class Station(
    val code: String,
    val nameEn: String,
    val nameHi: String,
    val nameMr: String,
    val cityEn: String,
    val stateEn: String,
    val zone: String,
) {
    fun localizedName(langCode: String): String = when (langCode) {
        "hi" -> nameHi
        "mr" -> nameMr
        else -> nameEn
    }
}

data class TrainStop(
    val stationCode: String,
    val stationName: String,
    val arrivalTime: String,   // "Source" or "HH:mm"
    val departureTime: String, // "Destination" or "HH:mm"
    val haltMinutes: Int,
    val distanceKm: Int,
    val dayNumber: Int,
    val platformHint: String = "—",
)

data class Train(
    val number: String,
    val name: String,
    val category: TrainCategory,
    val fromCode: String,
    val toCode: String,
    val departureTime: String,
    val arrivalTime: String,
    val durationLabel: String,
    val distanceKm: Int,
    val runningDays: Set<RunningDay>,
    val stops: List<TrainStop>,
    val availableClasses: List<String>,
    val isDemoReference: Boolean = true,
) {
    fun runsOnAllDays(): Boolean = runningDays.size == 7

    fun stopAt(code: String): TrainStop? = stops.firstOrNull { it.stationCode.equals(code, ignoreCase = true) }

    fun connectsStations(from: String, to: String): Boolean {
        val fromIdx = stops.indexOfFirst { it.stationCode.equals(from, ignoreCase = true) }
        val toIdx = stops.indexOfFirst { it.stationCode.equals(to, ignoreCase = true) }
        return fromIdx >= 0 && toIdx > fromIdx
    }

    fun departureMinutes(): Int = parseClockMinutes(departureTime) ?: Int.MAX_VALUE

    fun totalDurationMinutes(): Int {
        val first = stops.firstOrNull() ?: return Int.MAX_VALUE
        val last = stops.lastOrNull() ?: return Int.MAX_VALUE
        return computeSegmentMinutes(first, last) ?: Int.MAX_VALUE
    }
}

data class PnrPassengerRow(
    val passengerNumber: Int,
    val bookingStatus: String,
    val currentStatus: String,
    val coachBerth: String,
)

data class PnrStatusResult(
    val pnrNumber: String,
    val trainNumber: String,
    val trainName: String,
    val fromCode: String,
    val toCode: String,
    val journeyDate: String,
    val travelClass: String,
    val chartStatus: String,
    val passengers: List<PnrPassengerRow>,
    val isDemoSample: Boolean,
    val fetchedAtLabel: String,
)

sealed interface LiveLookupState<out T> {
    data object Idle : LiveLookupState<Nothing>
    data object Loading : LiveLookupState<Nothing>
    data class Success<T>(val data: T) : LiveLookupState<T>
    data class ApiNotConfigured(val message: String) : LiveLookupState<Nothing>
    data class Error(val message: String) : LiveLookupState<Nothing>
}

data class LiveTrainStatusResult(
    val trainNumber: String,
    val trainName: String,
    val journeyDateLabel: String,
    val currentStationCode: String,
    val currentStationName: String,
    val delayMinutes: Int,
    val statusNote: String,
    val updatedAtLabel: String,
    val isLiveAuthorizedData: Boolean,
)

data class RouteSearchResult(
    val train: Train,
    val boardingStop: TrainStop,
    val destinationStop: TrainStop,
    val segmentDistanceKm: Int,
) {
    fun boardingDepartureMinutes(): Int {
        val raw = boardingStop.departureTime.takeIf { it != "Destination" } ?: train.departureTime
        return parseClockMinutes(raw) ?: Int.MAX_VALUE
    }

    fun segmentDurationMinutes(): Int =
        computeSegmentMinutes(boardingStop, destinationStop) ?: train.totalDurationMinutes()

    fun segmentDurationLabel(): String {
        val mins = computeSegmentMinutes(boardingStop, destinationStop) ?: return train.durationLabel
        val h = mins / 60
        val m = mins % 60
        return if (m == 0) "${h}h" else "${h}h ${m}m"
    }
}

internal fun parseClockMinutes(clock: String): Int? {
    val parts = clock.trim().split(":")
    if (parts.size != 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    if (h !in 0..23 || m !in 0..59) return null
    return h * 60 + m
}

internal fun computeSegmentMinutes(from: TrainStop, to: TrainStop): Int? {
    val dep = parseClockMinutes(from.departureTime) ?: parseClockMinutes(from.arrivalTime) ?: return null
    val arr = parseClockMinutes(to.arrivalTime) ?: parseClockMinutes(to.departureTime) ?: return null
    val dayDiff = (to.dayNumber - from.dayNumber).coerceAtLeast(0)
    val total = dayDiff * 24 * 60 + (arr - dep)
    return if (total > 0) total else null
}

