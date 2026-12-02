package ru.edu.pr07;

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
    private static final DeliveryPolicyFactory FACTORY = new DeliveryPolicyFactory();
    private static final DeliveryService SERVICE = new DeliveryService(FACTORY);

    private static void money(double expected, double actual) {
        if (!(Math.abs(expected - actual) < 0.001)) throw new AssertionError("expected " + expected + ", got " + actual);
    }

    private static DeliveryRequest standard(double km, double kg) {
        return new DeliveryRequest(DeliveryType.STANDARD, km, kg, 12000);
    }

    private static DeliveryRequest express(double km, double kg, double order) {
        return new DeliveryRequest(DeliveryType.EXPRESS, km, kg, order);
    }

    private static void units() {
        var pickup = new PickupPolicy();
        var standard = new StandardCourierPolicy();
        var express = new ExpressPolicy();
        var pickupRequest = new DeliveryRequest(DeliveryType.PICKUP, 0, 0, 0);
        var shortExpress = express(5, 1.2, 4000);
        test("01 pickup supports any type", () -> equal(true, pickup.supports(shortExpress)));
        test("02 pickup cost", () -> money(0, pickup.calculateCost(shortExpress)));
        test("03 standard supported", () -> equal(true, standard.supports(standard(12, 15))));
        test("04 standard wrong type", () -> equal(false, standard.supports(shortExpress)));
        test("05 standard overweight", () -> equal(false, standard.supports(standard(12, 25))));
        test("06 standard per km", () -> money(600, standard.calculateCost(standard(12, 4.5))));
        test("07 standard minimum", () -> money(500, standard.calculateCost(standard(5, 4.5))));
        test("08 express supported", () -> equal(true, express.supports(express(5, 5, 4000))));
        test("09 express overweight", () -> equal(false, express.supports(express(5, 15, 4000))));
        test("10 express minimum and fee", () -> money(1040, express.calculateCost(shortExpress)));
        test("11 express 20 km and fee", () -> money(2100, express.calculateCost(express(20, 5, 10000))));
        test("12 factory standard", () -> equal(StandardCourierPolicy.class, FACTORY.get(DeliveryType.STANDARD).getClass()));
        test("13 factory express", () -> equal(ExpressPolicy.class, FACTORY.get(DeliveryType.EXPRESS).getClass()));
        test("14 factory pickup", () -> equal(PickupPolicy.class, FACTORY.get(DeliveryType.PICKUP).getClass()));
        test("15 service standard", () -> money(600, SERVICE.calculate(standard(12, 4.5))));
        check("16 service rejected request", "unsupported request", () -> SERVICE.calculate(standard(12, 25)));
        test("17 service pickup", () -> money(0, SERVICE.calculate(pickupRequest)));
        test("18 service express", () -> money(1040, SERVICE.calculate(shortExpress)));
        test("19 factory locker", () -> equal(LockerPolicy.class, FACTORY.get(DeliveryType.LOCKER).getClass()));
        test("20 locker at zero distance", () -> money(30, locker(0)));
        test("21 locker exact crossover", () -> money(30, locker(3)));
        test("22 locker beyond crossover", () -> money(40, locker(4)));
        check("23 negative distance", "invalid distance", () -> locker(-1));
        check("24 missing request", "request is null", () -> SERVICE.calculate(null));
        check("25 invalid delivery type", "No enum constant", () -> parse(new String[]{"UNKNOWN", "1", "1", "1"}));
    }

    private static double locker(double distance) {
        return SERVICE.calculate(new DeliveryRequest(DeliveryType.LOCKER, distance, 2, 0));
    }

    private static DeliveryRequest parse(String[] fields) {
        if (fields.length < 4) throw new IllegalArgumentException("expected type, distance, weight, amount");
        return new DeliveryRequest(DeliveryType.valueOf(fields[0]), Double.parseDouble(fields[1]),
                Double.parseDouble(fields[2]), Double.parseDouble(fields[3]));
    }

    private static void data(Path path) throws Exception {
        var lines = Files.readAllLines(path);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || line.startsWith("#")) continue;
            var fields = line.split(";", -1);
            String expected = fields.length == 5 ? fields[4] : "";
            check("data/" + (i + 1), expected.startsWith("SKIP:") ? expected.substring(5) : null, () -> {
                if (fields.length != 5) throw new IllegalArgumentException("expected five fields");
                var request = parse(fields);
                double cost = SERVICE.calculate(request);
                if (expected.startsWith("OK:cost=")) money(Double.parseDouble(expected.substring(8)), cost);
                else if (!expected.startsWith("SKIP:")) throw new AssertionError("missing expectation");
            });
        }
    }

    private static void interactive() {
        try (var input = new Scanner(System.in, "UTF-8")) {
            System.out.println("type distanceKm weightKg orderAmount");
            while (input.hasNextLine()) {
                String line = input.nextLine().strip();
                if (line.isEmpty() || line.equalsIgnoreCase("exit")) return;
                try {
                    var fields = line.split("[;\\s]+");
                    if (fields.length != 4) throw new IllegalArgumentException("expected four fields");
                    var request = parse(fields);
                    System.out.printf(Locale.ROOT, "Cost: %.2f%n", SERVICE.calculate(request));
                } catch (IllegalArgumentException error) {
                    System.out.println("Error: " + error.getMessage());
                }
            }
        }
    }
}
