package ru.edu.pr09;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class SalesAnalyticsService {
    private static final Comparator<Sale> BY_AMOUNT = Comparator.comparingDouble(Sale::amount);
    private static final int MANAGER_PREFIX_LENGTH = 30;
    private static final Comparator<Sale> TOP_ORDER = BY_AMOUNT.reversed()
            .thenComparing(sale -> managerKey(sale.manager()));

    private static String managerKey(String manager) {
        return manager.substring(0, Math.min(manager.length(), MANAGER_PREFIX_LENGTH));
    }

    public List<Sale> topSales(List<Sale> sales, double min, int limit) {
        return sales.stream()
                .filter(sale -> sale.amount() >= min)
                .sorted(TOP_ORDER)
                .limit(limit)
                .collect(Collectors.toList());
    }

    public Optional<Sale> maxSale(List<Sale> sales) {
        return sales.stream().max(BY_AMOUNT);
    }

    public Map<String, Double> totalsByManager(List<Sale> sales) {
        return sales.stream().collect(Collectors.groupingBy(Sale::manager,
                Collectors.summingDouble(Sale::amount)));
    }

    public double averageByRegion(List<Sale> sales, String region) {
        return sales.stream()
                .filter(sale -> sale.region().equals(region))
                .mapToDouble(Sale::amount)
                .average()
                .orElse(0.0);
    }
}
