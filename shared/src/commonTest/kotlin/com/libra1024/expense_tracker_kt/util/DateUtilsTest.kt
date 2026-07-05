package com.libra1024.expense_tracker_kt.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

class DateUtilsTest {

    @Test
    fun testValidDateString_toEpoch() {
        val dateString = "2023-01-01"
        val expectedEpoch = 1672531200000L
        val epoch = stringToEpoch(dateString)
        assertEquals(expectedEpoch, epoch)
    }

    @Test
    fun testInvalidDateString_returnsNull() {
        assertNull(stringToEpoch("invalid"))
        assertNull(stringToEpoch("2023-13-45"))
        assertNull(stringToEpoch(""))
        assertNull(stringToEpoch(null))
    }

    @Test
    fun testEpoch_toString() {
        val epoch = 1672531200000L
        val expectedString = "2023-01-01"
        val resultString = epochToString(epoch)
        assertEquals(expectedString, resultString)
    }

    @Test
    fun testNullEpoch_returnsNull() {
        assertNull(epochToString(null))
    }

    @Test
    fun testGetCurrentYearAndMonth() {
        val fixedDate = LocalDate(2023, 6, 15)
        val (year, month) = getCurrentYearAndMonth(fixedDate)
        assertEquals(2023, year)
        assertEquals(6, month)
    }

    @Test
    fun testIsDateWithinOrBeforeCurrentMonth_boundaryCases() {
        val fixedDate = LocalDate(2023, 6, 15)
        
        // Same month
        assertTrue(isDateWithinOrBeforeCurrentMonth(Instant.parse("2023-06-10T12:00:00Z").toEpochMilliseconds(), fixedDate))
        
        // Previous month
        assertTrue(isDateWithinOrBeforeCurrentMonth(Instant.parse("2023-05-31T12:00:00Z").toEpochMilliseconds(), fixedDate))
        
        // Next month
        assertFalse(isDateWithinOrBeforeCurrentMonth(Instant.parse("2023-07-01T12:00:00Z").toEpochMilliseconds(), fixedDate))
        
        // Previous year
        assertTrue(isDateWithinOrBeforeCurrentMonth(Instant.parse("2022-12-31T12:00:00Z").toEpochMilliseconds(), fixedDate))
        
        // Next year
        assertFalse(isDateWithinOrBeforeCurrentMonth(Instant.parse("2024-01-01T12:00:00Z").toEpochMilliseconds(), fixedDate))
    }
}
