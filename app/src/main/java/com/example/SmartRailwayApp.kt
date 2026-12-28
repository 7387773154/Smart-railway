package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.AppPreferences
import com.example.data.repository.RailwayRepository
import com.example.notifications.TatkalAlarmScheduler
import com.example.notifications.TatkalNotificationConstants

class AppContainer(application: Application) {
    private val database: AppDatabase = AppDatabase.getInstance(application)
    private val preferences: AppPreferences = AppPreferences(application)
    private val alarmScheduler: TatkalAlarmScheduler = TatkalAlarmScheduler(application)

    val railwayRepository: RailwayRepository = RailwayRepository(
        reminderDao = database.tatkalReminderDao(),
        recentRouteDao = database.recentRouteDao(),
        savedPnrDao = database.savedPnrDao(),
        favoriteTrainDao = database.favoriteTrainDao(),
        preferences = preferences,
        alarmScheduler = alarmScheduler,
    )
}

class SmartRailwayApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        TatkalNotificationConstants.ensureChannel(this)
        container = AppContainer(this)
    }
}
