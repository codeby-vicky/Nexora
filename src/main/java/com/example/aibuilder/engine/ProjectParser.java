package com.example.aibuilder.engine;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class ProjectParser {

    private final ObjectMapper mapper = new ObjectMapper();

    public JsonNode parse(String json) throws Exception {
        return mapper.readTree(json);
    }
}