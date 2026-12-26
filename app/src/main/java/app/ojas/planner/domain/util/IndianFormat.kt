package app.ojas.planner.domain.util

import app.ojas.planner.domain.model.GroceryCategory
import app.ojas.planner.domain.model.QuietHours
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToLong

object IndianFormat {
    private val ISO_FMT: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val DD_MM_YYYY: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val SHORT_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM")
    private val MONTH_YEAR: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")
    private val SAFE_FILENAME_RE = Regex("^[A-Za-z0-9._-]{1,80}$")
    private val TIME_24H_RE = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")

    fun todayIso(): String = LocalDate.now().format(ISO_FMT)

    fun parseIso(date: String): LocalDate? = runCatching { LocalDate.parse(date, ISO_FMT) }.getOrNull()

    fun formatDdMmYyyy(isoDate: String): String =
        parseIso(isoDate)?.format(DD_MM_YYYY) ?: isoDate

    fun formatShortDate(isoDate: String): String =
        parseIso(isoDate)?.format(SHORT_DATE) ?: isoDate

    fun formatMonthYear(date: LocalDate): String = date.format(MONTH_YEAR)

    /** Monday-first 7-day range containing [anchor]. */
    fun mondayWeekDates(anchor: LocalDate): List<LocalDate> {
        val diff = anchor.dayOfWeek.value - DayOfWeek.MONDAY.value
        val monday = anchor.minusDays(diff.toLong())
        return (0L..6L).map { monday.plusDays(it) }
    }

    /** Formats a rupee amount using authentic Indian lakh/crore grouping (e.g. ₹1,50,000). */
    fun formatInr(amount: Double): String {
        val negative = amount < 0
        val rounded = abs(amount).roundToLong()
        val digits = rounded.toString()
        val formatted = if (digits.length <= 3) {
            digits
        } else {
            val lastThree = digits.takeLast(3)
            val rest = digits.dropLast(3)
            val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
            "$groupedRest,$lastThree"
        }
        return if (negative) "-₹$formatted" else "₹$formatted"
    }

    fun formatTime12h(time24: String): String {
        if (!TIME_24H_RE.matches(time24)) return time24
        val parts = time24.split(":")
        val h = parts[0].toInt()
        val m = parts[1]
        val suffix = if (h >= 12) "PM" else "AM"
        val h12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return "%02d:%s %s".format(h12, m, suffix)
    }

    fun daysUntil(fromIso: String, toIso: String): Long {
        val from = parseIso(fromIso) ?: return 0L
        val to = parseIso(toIso) ?: return 0L
        return ChronoUnit.DAYS.between(from, to)
    }

    /** Returns true if [hour]:[minute] falls inside Quiet Hours (supports overnight midnight wrap). */
    fun isWithinQuietHours(hour: Int, minute: Int, quiet: QuietHours): Boolean {
        if (!quiet.enabled) return false
        val start = parseTimeMinutes(quiet.start) ?: (22 * 60)
        val end = parseTimeMinutes(quiet.end) ?: (7 * 60)
        val target = hour * 60 + minute
        if (start == end) return false
        return if (start < end) {
            target in start until end
        } else {
            target >= start || target < end
        }
    }

    private fun parseTimeMinutes(raw: String): Int? {
        if (!TIME_24H_RE.matches(raw)) return null
        val (h, m) = raw.split(":").map { it.toInt() }
        return h * 60 + m
    }

    /** Smart Indian kitchen shelf-life defaults for groceries & pantry. */
    fun suggestGroceryDefaults(label: String): Pair<Int, GroceryCategory>? {
        val lower = label.lowercase()
        return when {
            lower.contains("milk") || lower.contains("doodh") -> 3 to GroceryCategory.DAIRY
            lower.contains("curd") || lower.contains("dahi") || lower.contains("yogurt") -> 4 to GroceryCategory.DAIRY
            lower.contains("paneer") || lower.contains("tofu") -> 5 to GroceryCategory.DAIRY
            lower.contains("spinach") || lower.contains("palak") || lower.contains("coriander") || lower.contains("mint") -> 4 to GroceryCategory.VEGETABLES
            lower.contains("tomato") || lower.contains("banana") || lower.contains("cucumber") -> 5 to GroceryCategory.VEGETABLES
            lower.contains("onion") || lower.contains("potato") || lower.contains("apple") -> 14 to GroceryCategory.VEGETABLES
            lower.contains("bread") || lower.contains("pav") -> 4 to GroceryCategory.STAPLES
            lower.contains("rice") || lower.contains("dal") || lower.contains("atta") || lower.contains("ghee") -> 180 to GroceryCategory.STAPLES
            else -> null
        }
    }

    /** Strict allowlist for app-private local image filenames (prevents path traversal). */
    fun sanitizeRelativeFileName(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        if (raw.contains("..") || raw.contains('/') || raw.contains('\\')) return null
        return if (SAFE_FILENAME_RE.matches(raw)) raw else null
    }

    /** Neutralizes spreadsheet formula injection (OWASP CWE-1236) before CSV export. */
    fun neutralizeCsvCell(raw: String): String {
        val trimmed = raw.trim()
        val safe = if (trimmed.isNotEmpty() && trimmed[0] in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
            "'$trimmed"
        } else {
            trimmed
        }
        return "\"${safe.replace("\"", "\"\"")}\""
    }
}
