package ru.edu.pr08;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class SelfCheck {
    private static int passed;
    private static int failed;

    private static void test(String name, Checked action) {
        try {
            action.run();
            System.out.println("PASS " + name);
            passed++;
        } catch (Exception | AssertionError error) {
            System.out.println("FAIL " + name + ": " + error);
            failed++;
        }
    }

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) throw new AssertionError("expected " + expected + ", got " + actual);
    }

    @FunctionalInterface
    private interface Checked { void run() throws Exception; }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--interactive")) {
            interactive();
            return;
        }
        if (args.length == 0) units();
        if (args.length == 0 || args[0].equals("--data")) {
            data(Path.of(args.length > 1 ? args[1] : "data/sample.csv"));
        }
        System.out.printf("PASS: %d | FAIL: %d%n", passed, failed);
        if (failed > 0) System.exit(1);
    }

    private static final ClientParser PARSER = new ClientParser();
    private static final ClientValidator VALIDATOR = new ClientValidator();
    private static final ClientImporter IMPORTER = new ClientImporter();
    private static final String HEADER = "inn;name;email\n";
    private static final String LEGAL = "1234567890;Иван;ivan@mail.ru";
    private static final String INDIVIDUAL = "123456789012;Анна;anna@mail.ru";
    private static final String OTHER = "9876543210;Пётр;petr@mail.ru";

    private static ImportResult importRows(String... rows) throws IOException {
        var file = Files.createTempFile("clients-test", ".csv");
        try {
            Files.writeString(file, HEADER + String.join("\n", rows) + "\n");
            return IMPORTER.importFromFile(file);
        } finally {
            Files.deleteIfExists(file);
        }
    }

    private static void rejected(String name, String message, Checked action) {
        test(name, () -> {
            try {
                action.run();
                throw new AssertionError("expected rejection");
            } catch (IllegalArgumentException ex) {
                if (!ex.getMessage().contains(message)) throw new AssertionError(ex.getMessage());
            }
        });
    }

    private static void validate(String inn, String email) {
        VALIDATOR.validate(new ClientRecord(inn, "Имя", email), 2);
    }

    private static void units() {
        test("01 valid CSV line", () -> equal("1234567890", PARSER.parse(LEGAL, 2).inn()));
        rejected("02 missing field", "ожидается 3 поля", () -> PARSER.parse("1234567890;Имя", 3));
        test("03 blank line", () -> equal(null, PARSER.parse("", 3)));
        test("04 ten-digit INN", () -> validate("1234567890", "a@b"));
        test("05 twelve-digit INN", () -> validate("123456789012", "a@b"));
        rejected("06 eleven-digit INN", "10 или 12 цифр", () -> validate("12345678901", "a@b"));
        rejected("07 letters in INN", "только цифры", () -> validate("12345abc90", "a@b"));
        test("08 valid email", () -> validate("1234567890", "a@b"));
        rejected("09 missing @", "содержать @", () -> validate("1234567890", "ab"));
        rejected("10 empty email user", "пустая левая часть", () -> validate("1234567890", "@b"));
        test("11 three valid records", () -> { var r = importRows(LEGAL, INDIVIDUAL, OTHER); equal(3, r.getAccepted()); equal(0, r.getRejected()); });
        test("12 continue after two bad rows", () -> {
            var r = importRows("oops", "bad;Имя;a@b", OTHER);
            equal(1, r.getAccepted());
            equal(2, r.getRejected());
            equal(true, r.getErrors().get(0).startsWith("строка 2:"));
            equal(true, r.getErrors().get(1).startsWith("строка 3:"));
        });
        test("13 missing file raises IOException", () -> {
            var dir = Files.createTempDirectory("missing-client-file");
            try {
                IMPORTER.importFromFile(dir.resolve("missing.csv"));
                throw new AssertionError("expected IOException");
            } catch (IOException expected) {
                equal(true, expected instanceof java.nio.file.NoSuchFileException);
            } finally {
                Files.delete(dir);
            }
        });
        test("14 skip header", () -> { var r = importRows(LEGAL, OTHER); equal(2, r.getAccepted()); equal(0, r.getRejected()); });
        test("15 reject duplicate INN", () -> { var r = importRows(LEGAL, LEGAL); equal(1, r.getAccepted()); equal(1, r.getRejected()); equal(true, r.getErrors().getFirst().contains("дубликат")); });
        test("16 ignore empty rows", () -> { var r = importRows("", LEGAL, " ", OTHER); equal(2, r.getAccepted()); equal(0, r.getRejected()); });
        test("17 ImportResult counts", () -> { var r = new ImportResult(5, 2, List.of("a", "b")); equal(5, r.getAccepted()); equal(2, r.getRejected()); equal(List.of("a", "b"), r.getErrors()); });
        test("18 error format", () -> equal("строка 2: ожидается 3 поля", importRows("x;y").getErrors().getFirst()));
        test("19 email length 29", () -> validate("1234567890", "a".repeat(25) + "@b.c"));
        test("20 email length 30", () -> validate("1234567890", "a".repeat(26) + "@b.c"));
        rejected("21 email length 31", "email длиннее 30", () -> validate("1234567890", "a".repeat(27) + "@b.c"));
        rejected("22 empty domain", "пустая правая часть", () -> validate("1234567890", "a@"));
        rejected("23 repeated @", "один @", () -> validate("1234567890", "a@b@c"));
    }

    private static void data(Path path) throws Exception {
        var lines = Files.readAllLines(path);
        var result = IMPORTER.importFromFile(path);
        var records = new ArrayDeque<>(result.getRecords());
        var errors = new ArrayDeque<>(result.getErrors());
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || line.startsWith("#")) continue;
            int number = i + 1;
            if (i + 1 == lines.size() || !lines.get(i + 1).startsWith("# EXPECT ")) {
                test("data/" + number, () -> { throw new AssertionError("missing EXPECT comment"); });
                continue;
            }
            String expectation = lines.get(i + 1).substring(9);
            test("data/" + number, () -> {
                if (expectation.equals("OK")) {
                    var found = records.removeFirst();
                    equal(line.split(";", -1)[0], found.inn());
                } else {
                    String found = errors.removeFirst();
                    equal(true, found.startsWith("строка " + number + ": "));
                    equal(true, found.contains(expectation.substring(5)));
                }
            });
        }
        test("data/counters", () -> { equal(0, records.size()); equal(0, errors.size()); });
    }

    private static void interactive() {
        System.out.println("inn;name;email / exit");
        try (var input = new Scanner(System.in, "UTF-8")) {
            while (input.hasNextLine()) {
                String line = input.nextLine();
                if (line.isBlank() || line.equalsIgnoreCase("exit")) return;
                try {
                    var record = PARSER.parse(line, 1);
                    VALIDATOR.validate(record, 1);
                    System.out.println(record);
                } catch (IllegalArgumentException error) {
                    System.out.println(error.getMessage());
                }
            }
        }
    }
}
