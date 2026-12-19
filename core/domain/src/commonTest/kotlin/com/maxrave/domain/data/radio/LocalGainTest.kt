package com.maxrave.domain.data.radio

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LocalGainTest {
    @Test
    fun readsTheUsualSpellings() {
        assertEquals(-6.48f, LocalGain.parseDb("-6.48 dB"))
        assertEquals(1.2f, LocalGain.parseDb("+1.2 dB"))
        assertEquals(-6.48f, LocalGain.parseDb("-6,48 dB"))
        assertEquals(3f, LocalGain.parseDb("3"))
    }

    @Test
    fun rejectsNothingAndNonsense() {
        assertNull(LocalGain.parseDb(null))
        assertNull(LocalGain.parseDb(""))
        assertNull(LocalGain.parseDb("dB"))
        assertNull(LocalGain.parseDb("-120 dB"))
    }
}
