package com.jobin.poc.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;

@Service
public class ProfileStore {

    private final ObjectMapper mapper = new ObjectMapper();

    public JsonNode load(Path path) throws IOException {
        return mapper.readTree(path.toFile());
    }

    public JsonNode load(String resourcePath) throws IOException {
        ClassPathResource resource = new ClassPathResource(resourcePath);
        return mapper.readTree(resource.getInputStream());
    }
}
