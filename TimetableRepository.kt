package com.timeflow.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimetableRepository @Inject constructor(
    private val periodDao: PeriodDao,
    private val settingsDao: SettingsDao
) {
    fun observePeriods(day: DayOfWeek): Flow<List<PeriodEntity>> = periodDao.observePeriods(day)
    suspend fun getPeriods(day: DayOfWeek): List<PeriodEntity> = periodDao.getPeriods(day)
    fun observeSettings(): Flow<SettingsEntity> = settingsDao.observeSettings().map { it ?: SettingsEntity() }
    suspend fun getSettings(): SettingsEntity = settingsDao.getSettings() ?: SettingsEntity().also { settingsDao.save(it) }

    suspend fun savePeriod(period: PeriodEntity) {
        validate(period, periodDao.getPeriods(period.dayOfWeek).filterNot { it.id == period.id })
        periodDao.upsert(period)
    }
    suspend fun deletePeriod(period: PeriodEntity) = periodDao.delete(period)
    suspend fun replaceDay(day: DayOfWeek, periods: List<PeriodEntity>) {
        periods.forEach { validate(it, periods.filterNot { p -> p === it }) }
        periodDao.clearDay(day)
        periodDao.upsertAll(periods.map { it.copy(dayOfWeek = day) })
    }
    suspend fun saveSettings(settings: SettingsEntity) = settingsDao.save(settings)

    private fun validate(period: PeriodEntity, existing: List<PeriodEntity>) {
        val start = toMinutes(period.startTime); val end = toMinutes(period.endTime)
        require(period.subjectName.isNotBlank()) { "Subject name cannot be empty." }
        require(start in 0..1439 && end in 1..1440 && start < end) { "Invalid time range." }
        val overlap = existing.any { start < toMinutes(it.endTime) && end > toMinutes(it.startTime) }
        require(!overlap) { "Class times cannot overlap." }
    }
    companion object { fun toMinutes(hhmm: String): Int { val p = hhmm.split(":"); return p[0].toInt() * 60 + p[1].toInt() } }
}
