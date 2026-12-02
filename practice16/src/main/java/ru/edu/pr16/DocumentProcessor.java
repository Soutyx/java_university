package ru.edu.pr16;

public class DocumentProcessor {
    private static final int MIN_CONTENT_LENGTH = 30;

    public ProcessingResult process(Document document) throws InterruptedException {
        String content = document.content() == null ? "" : document.content().strip();
        int length = content.codePointCount(0, content.length());
        if (length < MIN_CONTENT_LENGTH) {
            throw new IllegalArgumentException("Document must contain at least " + MIN_CONTENT_LENGTH + " characters");
        }
        return new ProcessingResult(document.id(), length);
    }
}

