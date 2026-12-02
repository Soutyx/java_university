package ru.edu.pr16;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

public final class SelfCheck {
    private static void equal(Object expected, Object actual) {
        if (!java.util.Objects.equals(expected, actual)) throw new AssertionError(expected + " != " + actual);
    }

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
        var processor = new DocumentProcessor();
        var data = Files.readAllLines(Path.of("data/sample.csv"));
        var docs = data.subList(1, data.size()).stream().map(line -> {
            var f = line.split(";", -1);
            return new Document(f[0], f[1]);
        }).toList();
        var parallel = new BatchProcessor(8, processor);
        var result = parallel.processAll(docs);
        equal(2, result.successCount());
        equal(3, result.errorCount());
        check("29 characters rejected", result.errors().containsKey(0));
        check("30 characters accepted", !result.errors().containsKey(1));
        check("31 characters accepted", !result.errors().containsKey(2));
        check("blank rejected", result.errors().containsKey(3));
        check("outer spaces stripped", result.errors().containsKey(4));
        check("pool size 1", new BatchProcessor(1, processor).processAll(docs).errors().equals(result.errors()));
        check("pool size 8", result.successCount() == 2);
        rejects(IllegalArgumentException.class, () -> new BatchProcessor(0, processor));
        check("pool size 0 rejected", true);
        rejects(IllegalArgumentException.class, () -> new BatchProcessor(9, processor));
        check("pool size 9 rejected", true);
        check("empty input", parallel.processAll(List.of()).errorCount() == 0);
        var duplicates = parallel.processAll(List.of(new Document("same", "x"), new Document("same", "")));
        check("separate errors for duplicate document IDs", duplicates.errorCount() == 2);
        benchmark();
    }

    private static void benchmark() throws Exception {
        var workload = IntStream.range(0, 40)
                .mapToObj(i -> new Document("D" + i, "x".repeat(i % 5 == 0 ? 29 : 30))).toList();
        var delayed = new DocumentProcessor() {
            @Override
            public ProcessingResult process(Document doc) throws InterruptedException {
                Thread.sleep(12);
                return super.process(doc);
            }
        };
        long start = System.nanoTime();
        int sequentialCount = 0;
        for (Document doc : workload) {
            try {
                delayed.process(doc);
                sequentialCount++;
            } catch (IllegalArgumentException ex) {
                // Invalid documents are counted by the difference below.
            }
        }
        long sequential = System.nanoTime() - start;
        start = System.nanoTime();
        var parallel = new BatchProcessor(4, delayed).processAll(workload);
        long concurrent = System.nanoTime() - start;
        equal(sequentialCount, parallel.successCount());
        equal(workload.size() - sequentialCount, parallel.errorCount());
        System.out.printf("PASS same totals: %d success, %d errors%n", parallel.successCount(), parallel.errorCount());
        System.out.printf("BENCHMARK sequential=%d ms, pool(4)=%d ms%n",
                TimeUnit.NANOSECONDS.toMillis(sequential), TimeUnit.NANOSECONDS.toMillis(concurrent));
    }
}

