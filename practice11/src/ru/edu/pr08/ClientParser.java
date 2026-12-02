package ru.edu.pr08;

public class ClientParser {
    public ClientRecord parse(String line, int lineNumber) {
        if (line.isBlank()) return null;
        String[] fields = line.split(";", -1);
        if (fields.length != 3) {
            throw new IllegalArgumentException("строка " + lineNumber + ": ожидается 3 поля");
        }
        return new ClientRecord(fields[0].strip(), fields[1].strip(), fields[2].strip());
    }
}

