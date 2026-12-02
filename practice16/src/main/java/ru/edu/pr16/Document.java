package ru.edu.pr16;

public record Document(String id, String content) {
    public Document {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Document ID is required");
    }
}

