package com.example.ai.assistant.demo.tools;


import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorToolTest {

    private final CalculatorTool calculator =
            new CalculatorTool();

    @Test
    void shouldMultiplyNumbers() {

        BigDecimal result = calculator.calculate(
                new BigDecimal("125"),
                new BigDecimal("48"),
                "multiply"
        );

         System.out.println("Calculation Result: " + result);

        assertEquals(
                0,
                new BigDecimal("6000").compareTo(result)
        );
    }

    @Test
    void shouldRejectDivisionByZero() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        new BigDecimal("100"),
                        BigDecimal.ZERO,
                        "divide"
                )
        );
        System.out.println("Division by zero validation passed!");
    }
}
