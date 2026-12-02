package ru.edu.pr14;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BonusCalculatorTest {
    private final BonusCalculator calculator = new BonusCalculator();

    private double bonus(double salary, double kpi, int rating, int years) {
        return calculator.calculate(new EmployeePerformance(salary, kpi, rating, years));
    }

    @Test void belowKpiBoundary() { assertEquals(50, bonus(1000, 79.99, 5, 4), 1e-8); }
    @Test void kpiBoundaryIsInclusive() { assertEquals(100, bonus(1000, 80, 5, 4), 1e-8); }
    @Test void aboveKpiBoundary() { assertEquals(100, bonus(1000, 80.01, 5, 4), 1e-8); }
    @Test void seniorCoefficientStartsAtFiveYears() { assertEquals(130, bonus(1000, 80, 5, 5), 1e-8); }
    @Test void seniorCoefficientDoesNotApplyAtFourYears() { assertEquals(100, bonus(1000, 80, 5, 4), 1e-8); }
    @Test void zeroSalary() { assertEquals(0, bonus(0, 80, 5, 0), 1e-8); }
    @Test void rejectsNegativeSalary() { assertThrows(IllegalArgumentException.class, () -> bonus(-1, 80, 5, 0)); }
    @Test void rejectsNegativeKpi() { assertThrows(IllegalArgumentException.class, () -> bonus(1000, -1, 5, 0)); }
    @Test void rejectsNegativeTenure() { assertThrows(IllegalArgumentException.class, () -> bonus(1000, 80, 5, -1)); }
    @Test void rejectsRatingOutsideRange() {
        assertThrows(IllegalArgumentException.class, () -> bonus(1000, 80, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> bonus(1000, 80, 6, 0));
    }
    @Test void rejectsSpecialKpi() { assertThrows(IllegalArgumentException.class, () -> bonus(1000, Double.NaN, 5, 0)); }

    @ParameterizedTest
    @CsvSource({"1,20", "2,40", "3,60", "4,80", "5,100"})
    void ratingAffectsBaseBonus(int rating, double expected) {
        assertEquals(expected, bonus(1000, 80, rating, 0), 1e-8);
    }
}

