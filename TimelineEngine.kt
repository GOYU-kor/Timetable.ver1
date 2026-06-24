package com.timeflow.domain

import com.timeflow.data.PeriodEntity
import com.timeflow.data.TimetableRepository
import java.time.LocalTime
import kotlin.math.roundToInt

enum class SegmentState { COMPLETED, CURRENT, UPCOMING }

data class TimelineSegment(
    val period: PeriodEntity,
    val startMinute: Int,
    val endMinute: Int,
    val state: SegmentState
)

data class TimelineState(
    val segments: List<TimelineSegment>,
    val current: PeriodEntity?,
    val next: PeriodEntity?,
    val dayStartMinute: Int,
    val dayEndMinute: Int,
    val progress: Float,
    val remainingMinutes: Int?
)

class TimelineEngine {
    fun calculate(periods: List<PeriodEntity>, now: LocalTime = LocalTime.now()): TimelineState {
        val sorted = periods.sortedBy { TimetableRepository.toMinutes(it.startTime) }
        val nowMin = now.hour * 60 + now.minute
        val dayStart = sorted.firstOrNull()?.let { TimetableRepository.toMinutes(it.startTime) } ?: 0
        val dayEnd = sorted.lastOrNull()?.let { TimetableRepository.toMinutes(it.endTime) } ?: 1440
        val duration = (dayEnd - dayStart).coerceAtLeast(1)
        val current = sorted.firstOrNull { nowMin in TimetableRepository.toMinutes(it.startTime) until TimetableRepository.toMinutes(it.endTime) }
        val next = sorted.firstOrNull { TimetableRepository.toMinutes(it.startTime) > nowMin }
        val segments = sorted.map {
            val s = TimetableRepository.toMinutes(it.startTime)
            val e = TimetableRepository.toMinutes(it.endTime)
            TimelineSegment(
                period = it,
                startMinute = s,
                endMinute = e,
                state = when {
                    nowMin >= e -> SegmentState.COMPLETED
                    nowMin in s until e -> SegmentState.CURRENT
                    else -> SegmentState.UPCOMING
                }
            )
        }
        val progress = ((nowMin - dayStart).toFloat() / duration).coerceIn(0f, 1f)
        val remaining = current?.let { TimetableRepository.toMinutes(it.endTime) - nowMin }?.coerceAtLeast(0)
        return TimelineState(segments, current, next, dayStart, dayEnd, progress, remaining)
    }
}
