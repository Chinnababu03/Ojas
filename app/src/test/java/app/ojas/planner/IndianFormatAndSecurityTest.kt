package app.ojas.planner

import app.ojas.planner.domain.model.GroceryCategory
import app.ojas.planner.domain.model.QuietHours
import app.ojas.planner.domain.util.IndianFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class IndianFormatAndSecurityTest {

    @Test
    fun formatInr_usesAuthenticIndianGrouping() {
        assertEquals("₹0", IndianFormat.formatInr(0.0))
        assertEquals("₹950", IndianFormat.formatInr(950.0))
        assertEquals("₹42,850", IndianFormat.formatInr(42850.0))
        assertEquals("₹1,50,000", IndianFormat.formatInr(150000.0))
        assertEquals("₹1,25,00,000", IndianFormat.formatInr(12500000.0))
        assertEquals("-₹1,200", IndianFormat.formatInr(-1200.0))
    }

    @Test
    fun datesAndTimes_formatInIndianLocaleAndMondayFirstWeek() {
        assertEquals("26/12/2026", IndianFormat.formatDdMmYyyy("2026-12-26"))
        assertEquals("07:30 AM", IndianFormat.formatTime12h("07:30"))
        assertEquals("08:30 PM", IndianFormat.formatTime12h("20:30"))
        assertEquals("12:00 AM", IndianFormat.formatTime12h("00:00"))

        val week = IndianFormat.mondayWeekDates(LocalDate.of(2026, 12, 26)) // Saturday
        assertEquals(7, week.size)
        assertEquals(DayOfWeek.MONDAY, week.first().dayOfWeek)
        assertEquals(DayOfWeek.SUNDAY, week.last().dayOfWeek)
        assertEquals(LocalDate.of(2026, 12, 21), week.first())
    }

    @Test
    fun quietHours_handlesOvernightWrapAround() {
        val overnight = QuietHours(enabled = true, start = "22:00", end = "07:00")
        assertTrue(IndianFormat.isWithinQuietHours(23, 30, overnight))
        assertTrue(IndianFormat.isWithinQuietHours(6, 45, overnight))
        assertFalse(IndianFormat.isWithinQuietHours(8, 0, overnight))
        assertFalse(IndianFormat.isWithinQuietHours(15, 0, overnight))
        assertFalse(IndianFormat.isWithinQuietHours(23, 30, overnight.copy(enabled = false)))
    }

    @Test
    fun grocerySuggestions_mapIndianStaples() {
        val milk = IndianFormat.suggestGroceryDefaults("Amul Taaza Milk")
        assertEquals(3 to GroceryCategory.DAIRY, milk)
        val paneer = IndianFormat.suggestGroceryDefaults("Fresh Paneer")
        assertEquals(5 to GroceryCategory.DAIRY, paneer)
        val greens = IndianFormat.suggestGroceryDefaults("Baby Spinach")
        assertEquals(4 to GroceryCategory.VEGETABLES, greens)
    }

    @Test
    fun security_blocksPathTraversalAndCsvFormulaInjection() {
        assertNull(IndianFormat.sanitizeRelativeFileName("../secret.db"))
        assertNull(IndianFormat.sanitizeRelativeFileName("sub/photo.jpg"))
        assertNull(IndianFormat.sanitizeRelativeFileName("a\\b.jpg"))
        assertNull(IndianFormat.sanitizeRelativeFileName(""))
        assertEquals("moment_a1b2c3.jpg", IndianFormat.sanitizeRelativeFileName("moment_a1b2c3.jpg"))

        assertEquals("\"'=SUM(A1:A5)\"", IndianFormat.neutralizeCsvCell("=SUM(A1:A5)"))
        assertEquals("\"'+cmd\"", IndianFormat.neutralizeCsvCell("+cmd"))
        assertEquals("\"'@evil\"", IndianFormat.neutralizeCsvCell("@evil"))
        assertEquals("\"Groceries\"", IndianFormat.neutralizeCsvCell("Groceries"))
    }
}
