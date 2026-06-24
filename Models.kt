package com.timeflow.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

enum class ThemeMode { DARK, LIGHT }
enum class DayOfWeek { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }

@Entity(tableName = "periods")
data class PeriodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: DayOfWeek,
    val subjectName: String,
    val startTime: String,
    val endTime: String,
    val colorHex: String,
    val isHighlighted: Boolean = false
)

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val showRemainingTime: Boolean = true,
    val showNextClass: Boolean = true,
    val notificationRefreshIntervalMinutes: Int = 1
)

data class Timetable(val id: Long = 1, val name: String = "Default", val periods: List<PeriodEntity>)

class Converters {
    @TypeConverter fun toDay(value: String): DayOfWeek = DayOfWeek.valueOf(value)
    @TypeConverter fun fromDay(day: DayOfWeek): String = day.name
    @TypeConverter fun toTheme(value: String): ThemeMode = ThemeMode.valueOf(value)
    @TypeConverter fun fromTheme(mode: ThemeMode): String = mode.name
}

@Dao
interface PeriodDao {
    @Query("SELECT * FROM periods WHERE dayOfWeek = :day ORDER BY startTime ASC") fun observePeriods(day: DayOfWeek): Flow<List<PeriodEntity>>
    @Query("SELECT * FROM periods WHERE dayOfWeek = :day ORDER BY startTime ASC") suspend fun getPeriods(day: DayOfWeek): List<PeriodEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(period: PeriodEntity): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertAll(periods: List<PeriodEntity>)
    @Delete suspend fun delete(period: PeriodEntity)
    @Query("DELETE FROM periods WHERE dayOfWeek = :day") suspend fun clearDay(day: DayOfWeek)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM settings WHERE id = 1") fun observeSettings(): Flow<SettingsEntity?>
    @Query("SELECT * FROM settings WHERE id = 1") suspend fun getSettings(): SettingsEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun save(settings: SettingsEntity)
}

@Database(entities = [PeriodEntity::class, SettingsEntity::class], version = 1)
@TypeConverters(Converters::class)
abstract class TimeFlowDatabase : RoomDatabase() {
    abstract fun periodDao(): PeriodDao
    abstract fun settingsDao(): SettingsDao
}
