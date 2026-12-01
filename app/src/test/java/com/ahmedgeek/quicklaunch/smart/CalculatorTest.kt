package com.ahmedgeek.quicklaunch.smart

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorTest {
    @Test fun examplesAndPrecedence() {
        val cases = mapOf(
            "150+25" to "175", "500-120" to "380", "25*4" to "100", "25×4" to "100",
            "1000/8" to "125", "1000÷8" to "125", "100+20*3" to "160",
            "(100+20)*3" to "360", "-25+10" to "-15", "2.5*4" to "10",
            "0.1+0.2" to "0.3", "2*-3" to "-6", "2--3" to "5", "١٥٠+٢٥" to "175",
            " \t ( ( ۲٫۵ + .5 ) × +۲ ) − ١ " to "5", "8/2/2" to "2",
            "-2" to "-2", "+2" to "2", "(3)" to "3", "1/3" to "0.3333333333333333333333333333333333", "0-0.00" to "0",
        )
        for ((input, expected) in cases) assertEquals(input, expected, Calculator.evaluate(input))
    }

    @Test fun invalidIncompleteAndAmbiguousInputIsQuiet() {
        val cases = listOf(
            "", "123", "Calculator", "1Password", "2+ Music", "1+", "2/0", "2/(1-1)",
            "(2+3", "2+3)", "1 2+3", "1,000+2", "١٬٠٠٠+٢", "1.2.3+4", "1.+2", "2(3+4)",
            "(".repeat(25) + "2+3" + ")".repeat(25), "9".repeat(35) + "+1", "1+".repeat(100) + "1",
        )
        for (input in cases) assertNull(input, Calculator.evaluate(input))
    }
}
