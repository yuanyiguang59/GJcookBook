package com.example.gjcookbook.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StepTimeParserTest {
    @Test
    fun parsesChineseMinutes() {
        assertEquals(60, StepTimeParser.defaultMinutes("小火炖约 60 分钟，收汁至浓稠。"))
        assertEquals(3, StepTimeParser.defaultMinutes("小火焖 3 分钟。"))
    }

    @Test
    fun returnsNullWhenNoTime() {
        assertNull(StepTimeParser.defaultMinutes("撒葱花即可。"))
    }
}
