package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "tatkal_reminders")
data class TatkalReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val trainNumber: String,
    val trainName: String,
    val fromCode: String,
    val toCode: String,
    val tatkalClassCode: String, // "AC" or "SL"
    val journeyDateMillis: Long,
    val leadMinutes: Int,        // 15, 10, or 5 minutes before window opens
    val triggerAtMillis: Long,
    val isEnabled: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "recent_routes")
data class RecentRouteEntity(
    @PrimaryKey val routeKey: String, // e.g., "CSMT_PUNE"
    val fromCode: String,
    val toCode: String,
    val searchedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "saved_pnrs")
data class SavedPnrEntity(
    @PrimaryKey val pnrNumber: String, // 10-digit PNR number only — never stores passwords/OTPs/payment data
    val label: String,
    val checkedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "favorite_trains")
data class FavoriteTrainEntity(
    @PrimaryKey val trainNumber: String,
    val savedAtMillis: Long = System.currentTimeMillis(),
)

@Dao
interface TatkalReminderDao {
    @Query("SELECT * FROM tatkal_reminders ORDER BY triggerAtMillis ASC")
    fun observeAll(): Flow<List<TatkalReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: TatkalReminderEntity): Long

    @Query("UPDATE tatkal_reminders SET isEnabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Int, enabled: Boolean)

    @Query("DELETE FROM tatkal_reminders WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface RecentRouteDao {
    @Query("SELECT * FROM recent_routes ORDER BY searchedAtMillis DESC LIMIT 6")
    fun observeRecent(): Flow<List<RecentRouteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(route: RecentRouteEntity)

    @Query("DELETE FROM recent_routes WHERE routeKey = :routeKey")
    suspend fun delete(routeKey: String)
}

@Dao
interface SavedPnrDao {
    @Query("SELECT * FROM saved_pnrs ORDER BY checkedAtMillis DESC LIMIT 8")
    fun observeAll(): Flow<List<SavedPnrEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pnr: SavedPnrEntity)

    @Query("DELETE FROM saved_pnrs WHERE pnrNumber = :pnr")
    suspend fun delete(pnr: String)
}

@Dao
interface FavoriteTrainDao {
    @Query("SELECT trainNumber FROM favorite_trains ORDER BY savedAtMillis DESC")
    fun observeNumbers(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FavoriteTrainEntity)

    @Query("DELETE FROM favorite_trains WHERE trainNumber = :trainNumber")
    suspend fun delete(trainNumber: String)
}

@Database(
    entities = [
        TatkalReminderEntity::class,
        RecentRouteEntity::class,
        SavedPnrEntity::class,
        FavoriteTrainEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tatkalReminderDao(): TatkalReminderDao
    abstract fun recentRouteDao(): RecentRouteDao
    abstract fun savedPnrDao(): SavedPnrDao
    abstract fun favoriteTrainDao(): FavoriteTrainDao

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `favorite_trains` (`trainNumber` TEXT NOT NULL, `savedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`trainNumber`))",
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smart_railway.db",
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
