package com.example.aibuilder.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

@Service
public class OllamaService {

    private final ObjectMapper mapper = new ObjectMapper();

    public String generate(String model,
                           String prompt)
            throws Exception {

        URL url =
                new URL(
                        "http://localhost:1234/v1/chat/completions"
                );

        HttpURLConnection conn =
                (HttpURLConnection)
                        url.openConnection();

        conn.setRequestMethod("POST");

        conn.setRequestProperty(
                "Content-Type",
                "application/json"
        );

        conn.setDoOutput(true);

        conn.setConnectTimeout(30000);

        conn.setReadTimeout(600000);

        var requestBody =
                mapper.createObjectNode();

        requestBody.put(
                "model",
                "google/gemma-4-e4b"
        );

        requestBody.put(
                "temperature",
                0.2
        );

        requestBody.put(
                "top_p",
                0.9
        );

        requestBody.put(
                "stream",
                false
        );

        requestBody.put(
                "max_tokens",
                1024
        );

        var messages =
                mapper.createArrayNode();

        messages.add(
                mapper.createObjectNode()
                        .put("role", "user")
                        .put("content", prompt)
        );

        requestBody.set(
                "messages",
                messages
        );

        String requestJson =
                mapper.writeValueAsString(
                        requestBody
                );

        try (OutputStream os =
                     conn.getOutputStream()) {

            os.write(
                    requestJson.getBytes(
                            StandardCharsets.UTF_8
                    )
            );
        }

        int status =
                conn.getResponseCode();

        InputStream stream =
                status == 200
                        ? conn.getInputStream()
                        : conn.getErrorStream();

        StringBuilder response =
                new StringBuilder();

        try (BufferedReader reader =
                     new BufferedReader(
                             new InputStreamReader(
                                     stream,
                                     StandardCharsets.UTF_8
                             )
                     )) {

            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }

        String rawResponse =
                response.toString();

        if (status != 200) {

            throw new RuntimeException(
                    "LM Studio Error: "
                            + rawResponse
            );
        }

        JsonNode root =
                mapper.readTree(
                        rawResponse
                );

        return root
                .get("choices")
                .get(0)
                .get("message")
                .get("content")
                .asText();
    }
}