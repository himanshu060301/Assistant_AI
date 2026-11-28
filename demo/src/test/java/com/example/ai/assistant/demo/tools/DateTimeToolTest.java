package com.example.ai.assistant.demo.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DateTimeToolTest {

    private final DateTimeTool dateTimeTool =
            new DateTimeTool();

    @Test
    void shouldReturnCurrentDateTime() {

        String result = dateTimeTool.getCurrentDateTime();

        System.out.println("Current DateTime: " + result);

        assertNotNull(result);
        assertFalse(result.isBlank());
    }
}

