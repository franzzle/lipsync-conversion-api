package com.franzzle.tooling.lipsync.api.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.franzzle.tooling.lipsync.api.service.model.ProgressLine;
import jakarta.enterprise.context.ApplicationScoped;

//TODO parse ProgressType
@ApplicationScoped
public class ProgressLineParser {
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ProgressLine parse(String jsonLineContent) {
        try {
            return objectMapper.readValue(jsonLineContent, ProgressLine.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
