package com.libra1024.expense_tracker_kt.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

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
}
