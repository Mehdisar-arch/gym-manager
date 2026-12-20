package com.gym.service;

import java.io.IOException;
import java.nio.file.Path;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class ExportJsonService {

    private final ObjectMapper mapper;

    public ExportJsonService() {
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void exporterVersFichier(Object data, Path destination) {
        try {
            if (destination.getParent() != null) {
                java.nio.file.Files.createDirectories(destination.getParent());
            }
            mapper.writeValue(destination.toFile(), data);
        } catch (IOException e) {
            throw new IllegalStateException("Erreur lors de l'export JSON vers " + destination, e);
        }
    }

    public String toJson(Object data) {
        try {
            return mapper.writeValueAsString(data);
        } catch (IOException e) {
            throw new IllegalStateException("Erreur de sérialisation JSON", e);
        }
    }
}