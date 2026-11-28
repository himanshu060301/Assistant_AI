package com.example.ai.assistant.demo.tools;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

@Component
public class CalculatorTool {

    public BigDecimal calculate(
            BigDecimal a,
            BigDecimal b,
            String operation) {

        if (a == null || b == null || operation == null) {
            throw new IllegalArgumentException(
                    "Calculator arguments cannot be null");
        }

        return switch (operation.toLowerCase()) {

            case "add" -> a.add(b);

            case "subtract" -> a.subtract(b);

            case "multiply" -> a.multiply(b);

            case "divide" -> {
                if (b.compareTo(BigDecimal.ZERO) == 0) {
                    throw new IllegalArgumentException(
                            "Cannot divide by zero");
                }

                yield a.divide(
                        b,
                        10,
                        java.math.RoundingMode.HALF_UP
                );
            }

            default -> throw new IllegalArgumentException(
                    "Unsupported operation: " + operation);
        };
    }
}

