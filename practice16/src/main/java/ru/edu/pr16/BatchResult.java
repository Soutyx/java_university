package ru.edu.pr16;

import java.util.Map;
import java.util.TreeMap;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class BatchResult {
    private final AtomicInteger successCount = new AtomicInteger();
    private final Map<Integer, String> errors = new ConcurrentHashMap<>();

    void registerSuccess() { successCount.incrementAndGet(); }

    void registerError(int index, String message) { errors.put(index, message); }

    public int successCount() { return successCount.get(); }

    public int errorCount() { return errors.size(); }

    public Map<Integer, String> errors() { return Collections.unmodifiableMap(new TreeMap<>(errors)); }
}

