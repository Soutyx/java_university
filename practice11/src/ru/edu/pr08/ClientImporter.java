package ru.edu.pr08;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ClientImporter {
    private final ClientParser parser = new ClientParser();
    private final ClientValidator validator = new ClientValidator();

    public ImportResult importFromFile(Path path) throws IOException {
        Map<String, ClientRecord> accepted = new LinkedHashMap<>();
        List<String> errors = new ArrayList<>();
        try (var reader = Files.newBufferedReader(path)) {
            reader.readLine();
            String line;
            int number = 1;
            while ((line = reader.readLine()) != null) {
                number++;
                if (line.startsWith("#")) continue;
                try {
                    ClientRecord record = parser.parse(line, number);
                    if (record == null) continue;
                    validator.validate(record, number);
                    if (accepted.putIfAbsent(record.inn(), record) != null) {
                        throw new IllegalArgumentException("строка " + number + ": дубликат ИНН " + record.inn());
                    }
                } catch (IllegalArgumentException ex) {
                    errors.add(ex.getMessage());
                }
            }
        }
        return new ImportResult(accepted.size(), errors.size(), errors, List.copyOf(accepted.values()));
    }
}

