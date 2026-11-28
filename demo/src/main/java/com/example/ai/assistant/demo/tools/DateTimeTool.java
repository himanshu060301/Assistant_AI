package com.example.ai.assistant.demo.tools;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

@Component
public class DateTimeTool {

    public String getCurrentDateTime() {

        ZonedDateTime now = ZonedDateTime.now(
                ZoneId.systemDefault()
        );

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "EEEE, dd MMMM yyyy HH:mm:ss z"
                );

        return now.format(formatter);
    }
}

