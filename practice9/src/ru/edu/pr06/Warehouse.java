package ru.edu.pr06;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Warehouse {
    private static final int EXTRA_LIMIT = 30;
    private final Map<String, StockItem> items = new HashMap<>();
    private final List<StockMovement> movements = new ArrayList<>();

    public void addItem(StockItem item) {
        if (item == null) throw new IllegalArgumentException("item is null");
        checkExtra(item.getCategory(), item.getQuantity());
        StockItem copy = copyOf(item);
        if (items.putIfAbsent(copy.getCode(), copy) != null) {
            throw new IllegalArgumentException("code already exists: " + copy.getCode());
        }
    }

    public void receive(String code, int q) {
        StockItem item = requireItem(code);
        if (q <= 0) throw new IllegalArgumentException("q must be > 0");
        checkExtra(item.getCategory(), (long) item.getQuantity() + q);
        item.increase(q);
        movements.add(new StockMovement(code, MovementType.RECEIVE, q));
    }

    public void issue(String code, int q) {
        requireItem(code).decrease(q);
        movements.add(new StockMovement(code, MovementType.ISSUE, q));
    }

    public List<StockItem> findByCategory(Category category) {
        List<StockItem> result = new ArrayList<>();
        for (StockItem item : items.values()) {
            if (item.getCategory() == category) result.add(copyOf(item));
        }
        return result;
    }

    public Map<Category, Integer> totalsByCategory() {
        Map<Category, Integer> totals = new EnumMap<>(Category.class);
        for (StockItem item : items.values()) {
            totals.merge(item.getCategory(), item.getQuantity(), Math::addExact);
        }
        return totals;
    }

    public Set<String> codes() {
        return new HashSet<>(items.keySet());
    }

    private static void checkExtra(Category category, long quantity) {
        if (category == Category.EXTRA && quantity > EXTRA_LIMIT) {
            throw new IllegalArgumentException("EXTRA limit is " + EXTRA_LIMIT);
        }
    }

    public int itemsCount() { return items.size(); }
    public int movementsCount() { return movements.size(); }

    private StockItem requireItem(String code) {
        StockItem item = items.get(code);
        if (item == null) throw new IllegalArgumentException("code not found: " + code);
        return item;
    }

    private static StockItem copyOf(StockItem item) {
        return new StockItem(item.getCode(), item.getName(), item.getCategory(), item.getQuantity());
    }
}
