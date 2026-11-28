package com.example.ai.assistant.demo.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JarvisToolDefinitionsTest {

    private final JarvisToolDefinitions definitions =
            new JarvisToolDefinitions();

    @Test
    void shouldReturnTwoTools() {

        var tools = definitions.getTools();

        System.out.println("Available tools: " + tools);

        assertEquals(2, tools.size());
    }
}

