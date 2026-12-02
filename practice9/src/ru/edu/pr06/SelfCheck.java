package ru.edu.pr06;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class SelfCheck {
    private static int passed;
    private static int failed;

    private static void check(String name, String expectedError, Checked action) {
        try {
            action.run();
            if (expectedError != null) throw new AssertionError("expected " + expectedError);
            System.out.println("PASS " + name);
            passed++;
        } catch (Exception | AssertionError error) {
            if (expectedError != null && error instanceof IllegalArgumentException
                    && error.getMessage() != null && error.getMessage().contains(expectedError)) {
                System.out.println("PASS " + name);
                passed++;
            } else {
                System.out.println("FAIL " + name + ": " + error);
                failed++;
            }
        }
    }

    private static void test(String name, Checked action) { check(name, null, action); }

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
    private static StockItem item(String code, Category category, int quantity) {
        return new StockItem(code, "Equipment", category, quantity);
    }

    private static Warehouse warehouse() {
        Warehouse wh = new Warehouse();
        wh.addItem(item("NB-01", Category.COMPUTER, 12));
        return wh;
    }

    private static int quantity(Warehouse wh, Category category) {
        return wh.findByCategory(category).getFirst().getQuantity();
    }

    private static void units() {
        test("01 valid item", () -> equal(12, item("A", Category.COMPUTER, 12).getQuantity()));
        check("02 negative quantity", "quantity must be >= 0", () -> item("A", Category.COMPUTER, -1));
        test("03 increase", () -> { var x = item("A", Category.COMPUTER, 12); x.increase(5); equal(17, x.getQuantity()); });
        check("04 nonpositive movement", "q must be > 0", () -> item("A", Category.COMPUTER, 12).increase(0));
        test("05 decrease", () -> { var x = item("A", Category.COMPUTER, 12); x.decrease(5); equal(7, x.getQuantity()); });
        check("06 insufficient quantity", "quantity cannot become negative", () -> item("A", Category.COMPUTER, 12).decrease(13));
        test("07 add item", () -> equal(1, warehouse().itemsCount()));
        check("08 duplicate code", "code already exists", () -> warehouse().addItem(item("NB-01", Category.DISPLAY, 7)));
        check("09 null item", "item is null", () -> warehouse().addItem(null));
        test("10 receive", () -> { var wh = warehouse(); wh.receive("NB-01", 5); equal(17, quantity(wh, Category.COMPUTER)); equal(1, wh.movementsCount()); });
        check("11 receive unknown code", "code not found", () -> warehouse().receive("XX-99", 5));
        test("12 issue", () -> { var wh = warehouse(); wh.issue("NB-01", 3); equal(9, quantity(wh, Category.COMPUTER)); equal(1, wh.movementsCount()); });
        check("13 excessive issue", "quantity cannot become negative", () -> warehouse().issue("NB-01", 100));
        check("14 issue unknown code", "code not found", () -> warehouse().issue("XX-99", 3));
        test("15 category with two items", () -> { var wh = warehouse(); wh.addItem(item("B", Category.COMPUTER, 10)); equal(2, wh.findByCategory(Category.COMPUTER).size()); });
        test("16 absent category", () -> equal(List.of(), warehouse().findByCategory(Category.DISPLAY)));
        test("17 independent snapshot", () -> { var wh = warehouse(); var result = wh.findByCategory(Category.COMPUTER); result.getFirst().increase(100); result.clear(); equal(12, quantity(wh, Category.COMPUTER)); });
        test("18 totals", () -> { var wh = warehouse(); wh.addItem(item("M", Category.DISPLAY, 7)); wh.addItem(item("K", Category.PERIPHERAL, 20)); equal(Map.of(Category.COMPUTER, 12, Category.DISPLAY, 7, Category.PERIPHERAL, 20), wh.totalsByCategory()); });
        test("19 EXTRA accepts exact limit", () -> {
            var wh = new Warehouse();
            wh.addItem(item("E", Category.EXTRA, 30));
            equal(30, quantity(wh, Category.EXTRA));
        });
        check("20 EXTRA initial above limit", "EXTRA limit", () -> new Warehouse().addItem(item("E", Category.EXTRA, 31)));
        test("21 EXTRA receipt reaches limit", () -> {
            var wh = new Warehouse();
            wh.addItem(item("E", Category.EXTRA, 29));
            wh.receive("E", 1);
            equal(30, quantity(wh, Category.EXTRA));
            equal(1, wh.movementsCount());
        });
        test("22 EXTRA failed receipt is atomic", () -> {
            var wh = new Warehouse();
            wh.addItem(item("E", Category.EXTRA, 29));
            try {
                wh.receive("E", 2);
                throw new AssertionError("receipt should have failed");
            } catch (IllegalArgumentException ex) {
                equal(true, ex.getMessage().contains("EXTRA limit"));
            }
            equal(29, quantity(wh, Category.EXTRA));
            equal(0, wh.movementsCount());
        });
        test("23 issue to zero", () -> { var wh = warehouse(); wh.issue("NB-01", 12); equal(0, quantity(wh, Category.COMPUTER)); });
        test("24 independent set of codes", () -> { var wh = warehouse(); var codes = wh.codes(); equal(Set.of("NB-01"), codes); codes.clear(); equal(Set.of("NB-01"), wh.codes()); });
    }

    private static void data(Path path) throws Exception {
        var lines = Files.readAllLines(path);
        var wh = new Warehouse();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || line.startsWith("#")) continue;
            String name = "data/" + (i + 1);
            String[] fields = line.split(";", -1);
            if (fields.length < 4 || fields.length > 5 || Arrays.stream(fields).anyMatch(s -> !s.equals(s.strip()))) {
                test(name, () -> { throw new IllegalArgumentException("invalid CSV fields"); });
                continue;
            }
            String expected = fields.length == 5 ? fields[4] : "";
            check(name, expected.startsWith("SKIP:") ? expected.substring(5) : null, () -> {
                Category category;
                try { category = Category.valueOf(fields[2]); }
                catch (IllegalArgumentException ex) { throw new IllegalArgumentException("category not found", ex); }
                int initial = Integer.parseInt(fields[3]);
                wh.addItem(new StockItem(fields[0], fields[1], category, initial));
                if (!expected.isEmpty()) equal("OK:qty=" + actualQuantity(wh, category, fields[0]), expected);
            });
        }
    }

    private static int actualQuantity(Warehouse wh, Category category, String code) {
        return wh.findByCategory(category).stream().filter(x -> x.getCode().equals(code))
                .findFirst().orElseThrow().getQuantity();
    }

    private static void interactive() {
        var wh = new Warehouse();
        try (var input = new Scanner(System.in, "UTF-8")) {
            while (input.hasNextLine()) {
                var parts = input.nextLine().strip().split("\\s+");
                if (parts[0].equals("exit")) return;
                try {
                    switch (parts[0]) {
                        case "add" -> wh.addItem(new StockItem(parts[1], parts[2], Category.valueOf(parts[3]), Integer.parseInt(parts[4])));
                        case "receive" -> wh.receive(parts[1], Integer.parseInt(parts[2]));
                        case "issue" -> wh.issue(parts[1], Integer.parseInt(parts[2]));
                        case "find" -> System.out.println(wh.findByCategory(Category.valueOf(parts[1])));
                        case "totals" -> System.out.println(wh.totalsByCategory());
                        default -> System.out.println("add / receive / issue / find / totals / exit");
                    }
                } catch (IllegalArgumentException | IndexOutOfBoundsException error) {
                    System.out.println("Error: " + error.getMessage());
                }
            }
        }
    }
}
