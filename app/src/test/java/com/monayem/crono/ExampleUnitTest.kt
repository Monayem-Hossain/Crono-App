package com.monayem.crono

import com.monayem.crono.data.TimeUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ExampleUnitTest {

    @Test
    fun testParseAndFormatTime() {
        assertEquals("11:23", TimeUtils.parseAndFormatTime("1123"))
        assertEquals("09:30", TimeUtils.parseAndFormatTime("930"))
        assertEquals("08:30", TimeUtils.parseAndFormatTime("0830"))
        assertEquals("09:30", TimeUtils.parseAndFormatTime("9:30"))
        assertEquals("11:23", TimeUtils.parseAndFormatTime("11:23"))
    }

    @Test
    fun testIsValidTime() {
        assertTrue(TimeUtils.isValidTime("1123"))
        assertTrue(TimeUtils.isValidTime("930"))
        assertTrue(TimeUtils.isValidTime("11:23"))
        assertTrue(TimeUtils.isValidTime("09:30"))
        assertFalse(TimeUtils.isValidTime("2500"))
        assertFalse(TimeUtils.isValidTime("abcd"))
    }

    @Test
    fun testEndTimeLogic() {
        // Class from 10:00 to 11:23
        val cal1122 = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 11)
            set(Calendar.MINUTE, 22)
        }
        val cal1123 = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 11)
            set(Calendar.MINUTE, 23)
        }

        // At 11:22, the class ending at 11:23 is ONGOING
        assertTrue(TimeUtils.isCurrentTimeInRange("1000", "1123", cal1122))

        // At 11:23, the class ending at 11:23 is FINISHED
        assertFalse(TimeUtils.isCurrentTimeInRange("1000", "1123", cal1123))
    }

    @Test
    fun testGetDateForDayOfWeek() {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.OCTOBER)
            set(Calendar.DAY_OF_MONTH, 15)
        }
        val fridayDate = getDateForDayOfWeek("FRIDAY", cal)
        assertEquals("16-10-2026", fridayDate)
    }
}
