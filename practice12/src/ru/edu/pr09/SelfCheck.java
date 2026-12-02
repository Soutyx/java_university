package ru.edu.pr09;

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

    private static final SalesAnalyticsService SERVICE = new SalesAnalyticsService();
    private static final Sale S1 = new Sale("S1", "Ivanov", "Moscow", 150000);
    private static final Sale S2 = new Sale("S2", "Petrova", "SPb", 92000);
    private static final Sale S3 = new Sale("S3", "Ivanov", "Moscow", 240000);
    private static final Sale S4 = new Sale("S4", "Lee", "Kazan", 45000);

    private static List<String> ids(List<Sale> sales) {
        return sales.stream().map(Sale::id).toList();
    }

    private static void units() {
        var sales = new ArrayList<>(List.of(S1, S2, S3, S4));
        var s9 = new Sale("S9", "Aaron", "Moscow", 150000);
        test("01 top order and threshold", () -> equal(List.of(S3, S1, S2), SERVICE.topSales(sales, 50000, 3)));
        test("02 empty top", () -> equal(List.of(), SERVICE.topSales(List.of(), 0, 3)));
        test("03 all below minimum", () -> equal(List.of(), SERVICE.topSales(sales, 500000, 3)));
        test("04 limit", () -> equal(2, SERVICE.topSales(sales, 0, 2).size()));
        test("05 input unchanged", () -> { SERVICE.topSales(sales, 0, 3); equal(List.of(S1, S2, S3, S4), sales); });
        test("06 max sale", () -> equal(Optional.of(S3), SERVICE.maxSale(sales)));
        test("07 missing max", () -> equal(Optional.empty(), SERVICE.maxSale(List.of())));
        test("08 only sale", () -> equal(Optional.of(S1), SERVICE.maxSale(List.of(S1))));
        test("09 totals by manager", () -> equal(Map.of("Ivanov", 390000.0, "Lee", 45000.0, "Petrova", 92000.0), SERVICE.totalsByManager(sales)));
        test("10 empty totals", () -> equal(Map.of(), SERVICE.totalsByManager(List.of())));
        test("11 one manager", () -> equal(Map.of("Ivanov", 390000.0), SERVICE.totalsByManager(List.of(S1, S3))));
        test("12 Moscow average", () -> equal(195000.0, SERVICE.averageByRegion(sales, "Moscow")));
        test("13 absent region", () -> equal(0.0, SERVICE.averageByRegion(sales, "Omsk")));
        test("14 empty average", () -> equal(0.0, SERVICE.averageByRegion(List.of(), "Moscow")));
        test("15 primary amount order", () -> equal(S3, SERVICE.topSales(List.of(S4, S3), 0, 2).getFirst()));
        test("16 secondary manager order", () -> equal(List.of(s9, S1), SERVICE.topSales(List.of(s9, S1), 0, 2)));
        test("17 repeated calls independent", () -> { var result = SERVICE.topSales(sales, 0, 4); result.clear(); equal(4, SERVICE.topSales(sales, 0, 4).size()); });
        test("18 new list after collect", () -> { if (SERVICE.topSales(sales, 0, 4) == sales) throw new AssertionError("same list"); });
        test("19 manager tie before limit", () -> equal(List.of(s9), SERVICE.topSales(List.of(S1, s9), 150000, 1)));
        test("20 amount outranks manager", () -> equal(List.of(S3, s9, S1), SERVICE.topSales(List.of(s9, S1, S3), 150000, 3)));
        test("21 zero limit", () -> equal(List.of(), SERVICE.topSales(sales, 0, 0)));
        test("22 manager prefix length 30", () -> {
            String prefix = "A".repeat(30);
            var later = new Sale("X", prefix + "Z", "Moscow", 10);
            var earlier = new Sale("Y", prefix + "A", "Moscow", 10);
            equal(List.of(later, earlier), SERVICE.topSales(List.of(later, earlier), 10, 2));
        });
        test("23 malformed amount", () -> {
            try {
                parse(new String[]{"X", "Ivanov", "Moscow", "bad"});
                throw new AssertionError("invalid amount accepted");
            } catch (NumberFormatException expected) {
                equal(true, expected.getMessage().contains("bad"));
            }
        });
    }

    private static Sale parse(String[] fields) {
        if (fields.length < 4 || fields[0].isBlank() || fields[1].isBlank() || fields[2].isBlank()) {
            throw new IllegalArgumentException("expected id, manager, region, amount");
        }
        double amount = Double.parseDouble(fields[3]);
        if (!Double.isFinite(amount) || amount < 0) throw new IllegalArgumentException("invalid amount");
        return new Sale(fields[0], fields[1], fields[2], amount);
    }

    private static void data(Path path) throws Exception {
        var lines = Files.readAllLines(path);
        var sales = new ArrayList<Sale>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || line.startsWith("#")) continue;
            test("data/" + (i + 1), () -> {
                var fields = line.split(";", -1);
                if (fields.length != 5) throw new IllegalArgumentException("expected five fields");
                var sale = parse(fields);
                boolean group = switch (fields[4]) {
                    case "OK:ABOVE" -> true;
                    case "OK:BELOW" -> false;
                    default -> throw new IllegalArgumentException("invalid expectation");
                };
                equal(group, !SERVICE.topSales(List.of(sale), 50000, 1).isEmpty());
                sales.add(sale);
            });
        }
        for (String line : lines) {
            if (line.startsWith("# TOP ")) {
                test("data/top order", () -> equal(List.of(line.substring(6).split(",")), ids(SERVICE.topSales(sales, 50000, sales.size()))));
            }
        }
    }

    private static void interactive() {
        var sales = new ArrayList<Sale>();
        System.out.println("id;manager;region;amount / exit");
        try (var input = new Scanner(System.in, "UTF-8")) {
            while (input.hasNextLine()) {
                String line = input.nextLine();
                if (line.isBlank() || line.equalsIgnoreCase("exit")) return;
                try {
                    sales.add(parse(line.split(";", -1)));
                    System.out.println("Top: " + SERVICE.topSales(sales, 50000, 3));
                    System.out.println("Max: " + SERVICE.maxSale(sales));
                } catch (IllegalArgumentException error) {
                    System.out.println("Error: " + error.getMessage());
                }
            }
        }
    }
}
