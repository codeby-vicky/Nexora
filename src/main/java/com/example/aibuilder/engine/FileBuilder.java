package com.example.aibuilder.engine;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;

@Component
public class FileBuilder {

    public void buildProject(JsonNode root) throws Exception {

        String basePath = "generated-project/";
        new File(basePath).mkdirs();

        JsonNode files = root.get("files");

        for (JsonNode fileNode : files) {

            String path = fileNode.get("path").asText();
            String content = fileNode.get("content").asText();

            File file = new File(basePath + path);

            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }

            try (FileWriter writer = new FileWriter(file)) {
                writer.write(content);
            }
        }
    }
}