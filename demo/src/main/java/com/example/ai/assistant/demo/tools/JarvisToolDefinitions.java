package com.example.ai.assistant.demo.tools;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class JarvisToolDefinitions {

    public List<Map<String, Object>> getTools() {

        Map<String, Object> calculatorParameters = Map.of(
                "type", "object",
                "properties", Map.of(
                        "a", Map.of(
                                "type", "number",
                                "description", "First number"
                        ),
                        "b", Map.of(
                                "type", "number",
                                "description", "Second number"
                        ),
                        "operation", Map.of(
                                "type", "string",
                                "enum", List.of(
                                        "add",
                                        "subtract",
                                        "multiply",
                                        "divide"
                                )
                        )
                ),
                "required", List.of("a", "b", "operation")
        );

        Map<String, Object> calculatorFunction = Map.of(
                "name", "calculator",
                "description", "Perform basic mathematical calculations",
                "parameters", calculatorParameters
        );

        Map<String, Object> calculatorTool = Map.of(
                "type", "function",
                "function", calculatorFunction
        );

        Map<String, Object> dateTimeParameters = Map.of(
                "type", "object",
                "properties", Map.of()
        );

        Map<String, Object> dateTimeFunction = Map.of(
                "name", "get_current_datetime",
                "description", "Get the current date and time",
                "parameters", dateTimeParameters
        );

        Map<String, Object> dateTimeTool = Map.of(
                "type", "function",
                "function", dateTimeFunction
        );

        return List.of(calculatorTool, dateTimeTool);
    }
}
