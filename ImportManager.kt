package com.timeflow.importer

import com.timeflow.data.DayOfWeek
import com.timeflow.data.PeriodEntity

interface ExperimentalImporter { suspend fun import(raw: String): Result<List<PeriodEntity>> }
class ComciganImporter : ExperimentalImporter { override suspend fun import(raw: String) = Result.failure<List<PeriodEntity>>(UnsupportedOperationException("Comcigan import is experimental. Use CSV/JSON/ICS fallback.")) }
class EverytimeImporter : ExperimentalImporter { override suspend fun import(raw: String) = Result.failure<List<PeriodEntity>>(UnsupportedOperationException("Everytime import is experimental. Use CSV/JSON/ICS fallback.")) }

class ImportManager {
    fun importCsv(text: String): Result<List<PeriodEntity>> = runCatching {
        text.lineSequence().dropWhile { it.startsWith("dayOfWeek", true) || it.isBlank() }.map { line ->
            val c = line.split(",").map { it.trim() }
            PeriodEntity(dayOfWeek = DayOfWeek.valueOf(c[0].uppercase()), subjectName = c[1], startTime = c[2], endTime = c[3], colorHex = c.getOrElse(4){"#60A5FA"}, isHighlighted = c.getOrElse(5){"false"}.toBoolean())
        }.toList()
    }

    fun importJson(text: String): Result<List<PeriodEntity>> = runCatching {
        val itemRegex = Regex("\\{([^}]*)}")
        itemRegex.findAll(text).map { match ->
            val map = Regex("\"(\\w+)\"\\s*:\\s*(\"[^\"]*\"|true|false)").findAll(match.value).associate { it.groupValues[1] to it.groupValues[2].trim('"') }
            PeriodEntity(dayOfWeek = DayOfWeek.valueOf(map.getValue("dayOfWeek").uppercase()), subjectName = map.getValue("subjectName"), startTime = map.getValue("startTime"), endTime = map.getValue("endTime"), colorHex = map["colorHex"] ?: "#60A5FA", isHighlighted = map["isHighlighted"]?.toBoolean() ?: false)
        }.toList()
    }

    fun importIcs(text: String, defaultColor: String = "#60A5FA"): Result<List<PeriodEntity>> = runCatching {
        text.split("BEGIN:VEVENT").drop(1).mapNotNull { block ->
            val summary = Regex("SUMMARY:(.+)").find(block)?.groupValues?.get(1)?.trim() ?: return@mapNotNull null
            val start = Regex("DTSTART(?:;[^:]*)?:(\\d{8})T?(\\d{4})").find(block) ?: return@mapNotNull null
            val end = Regex("DTEND(?:;[^:]*)?:(\\d{8})T?(\\d{4})").find(block) ?: return@mapNotNull null
            val day = java.time.LocalDate.parse(start.groupValues[1], java.time.format.DateTimeFormatter.BASIC_ISO_DATE).dayOfWeek.value
            PeriodEntity(dayOfWeek = DayOfWeek.entries[day - 1], subjectName = summary, startTime = start.groupValues[2].chunked(2).joinToString(":"), endTime = end.groupValues[2].chunked(2).joinToString(":"), colorHex = defaultColor)
        }
    }
}
