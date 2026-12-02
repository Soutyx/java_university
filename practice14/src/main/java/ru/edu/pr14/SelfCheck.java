package ru.edu.pr14;

import java.nio.file.Files;
import java.nio.file.Path;

public final class SelfCheck {
    private static void rejects(Class<? extends RuntimeException> expected, Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected " + expected.getSimpleName());
        } catch (RuntimeException ex) {
            if (!expected.isInstance(ex)) throw ex;
        }
    }

    private static void check(String label, boolean ok) {
        if (!ok) throw new AssertionError(label);
        System.out.println("PASS " + label);
    }
    public static void main(String[] args) throws Exception {
        var calculator = new BonusCalculator();
        var data = Files.readAllLines(Path.of("data/sample.csv"));
        for (String line : data.subList(1, data.size())) {
            var f = line.split(";");
            var p = new EmployeePerformance(Double.parseDouble(f[1]), Double.parseDouble(f[2]),
                    Integer.parseInt(f[3]), Integer.parseInt(f[4]));
            if (f[5].equals("INVALID")) {
                rejects(IllegalArgumentException.class, () -> calculator.calculate(p));
                check(f[0], true);
            } else {
                check(f[0], Math.abs(Double.parseDouble(f[5]) - calculator.calculate(p)) < 0.000001);
            }
        }
        rejects(IllegalArgumentException.class, () -> calculator.calculate(null));
        check("missing performance", true);
    }
}

