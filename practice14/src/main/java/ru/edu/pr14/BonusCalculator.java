package ru.edu.pr14;

public final class BonusCalculator {
    private static final double KPI_THRESHOLD = 80;
    private static final int SENIOR_YEARS = 5;
    private static final double SENIOR_COEFFICIENT = 1.30;

    public double calculate(EmployeePerformance p) {
        if (p == null || !Double.isFinite(p.salary()) || !Double.isFinite(p.kpiPercent())
                || p.salary() < 0 || p.kpiPercent() < 0 || p.years() < 0
                || p.rating() < 1 || p.rating() > 5) {
            throw new IllegalArgumentException("Expected nonnegative salary, KPI and years, with rating 1 to 5");
        }
        double kpiCoefficient = p.kpiPercent() >= KPI_THRESHOLD ? 1.0 : 0.5;
        double seniorCoefficient = p.years() >= SENIOR_YEARS ? SENIOR_COEFFICIENT : 1.0;
        return p.salary() * (p.rating() * 0.02) * kpiCoefficient * seniorCoefficient;
    }
}

