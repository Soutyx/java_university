package ru.edu.pr08;

import java.util.List;

public class ImportResult {
    private final int accepted;
    private final int rejected;
    private final List<String> errors;
    private final List<ClientRecord> records;

    public ImportResult(int accepted, int rejected, List<String> errors) {
        this(accepted, rejected, errors, List.of());
    }

    public ImportResult(int accepted, int rejected, List<String> errors, List<ClientRecord> records) {
        this.accepted = accepted;
        this.rejected = rejected;
        this.errors = List.copyOf(errors);
        this.records = List.copyOf(records);
    }

    public int getAccepted() { return accepted; }
    public int getRejected() { return rejected; }
    public List<String> getErrors() { return errors; }
    public List<ClientRecord> getRecords() { return records; }
}

