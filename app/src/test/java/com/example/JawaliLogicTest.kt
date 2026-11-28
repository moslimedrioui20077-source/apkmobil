package com.example

import com.example.domain.ExpressionEvaluator
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class JawaliLogicTest {

    @Test
    fun `calculator evaluates arithmetic precedence correctly`() {
        assertEquals("14", ExpressionEvaluator.evaluate("2+3×4"))
        assertEquals("20", ExpressionEvaluator.evaluate("(2+3)×4"))
        assertEquals("2.5", ExpressionEvaluator.evaluate("5÷2"))
        assertEquals("-3", ExpressionEvaluator.evaluate("-5+2"))
    }

    @Test
    fun `calculator handles division by zero gracefully`() {
        assertNull(ExpressionEvaluator.evaluate("10÷0"))
    }

    @Test
    fun `unit converter converts length and temperature accurately`() {
        val km = UnitConverterEngine.lengthUnits.first { it.id == "km" }
        val m = UnitConverterEngine.lengthUnits.first { it.id == "m" }
        assertEquals(2500.0, UnitConverterEngine.convert(2.5, UnitCategory.LENGTH, km, m), 0.001)

        val c = UnitConverterEngine.tempUnits.first { it.id == "c" }
        val f = UnitConverterEngine.tempUnits.first { it.id == "f" }
        assertEquals(212.0, UnitConverterEngine.convert(100.0, UnitCategory.TEMPERATURE, c, f), 0.001)
    }
}
