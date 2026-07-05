package com.libra1024.expense_tracker_kt.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DateUtilsTest {

    @Test
    fun testDateConversion() {
        val dateString = "2023-01-01"
        val epoch = stringToEpoch(dateString)
        val resultString = epochToString(epoch)
        assertEquals(dateString, resultString)
        
        assertNull(stringToEpoch(null))
        assertNull(epochToString(null))
    }
}
