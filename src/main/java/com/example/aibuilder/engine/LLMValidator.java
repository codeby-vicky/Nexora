package com.example.aibuilder.engine;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class LLMValidator {

    private final ObjectMapper mapper = new ObjectMapper();

    public JsonNode validateAndParse(String output) throws Exception {
        return mapper.readTree(output);
    }

    public boolean isValid(String output) {
        try {
            mapper.readTree(output);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}