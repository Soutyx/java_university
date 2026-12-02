package ru.edu.pr16;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class BatchProcessor {
    private final int poolSize;
    private final DocumentProcessor processor;

    public BatchProcessor(int poolSize, DocumentProcessor processor) {
        if (poolSize < 1 || poolSize > 8) throw new IllegalArgumentException("Pool size must be 1 to 8");
        this.poolSize = poolSize;
        this.processor = Objects.requireNonNull(processor, "processor");
    }

    public BatchResult processAll(List<Document> documents) throws InterruptedException {
        var input = List.copyOf(documents);
        var result = new BatchResult();
        var executor = Executors.newFixedThreadPool(poolSize);
        try {
            var futures = new ArrayList<Future<Void>>(input.size());
            for (Document document : input) {
                Callable<Void> task = () -> {
                    processor.process(document);
                    result.registerSuccess();
                    return null;
                };
                futures.add(executor.submit(task));
            }
            for (int i = 0; i < futures.size(); i++) {
                try {
                    futures.get(i).get();
                } catch (ExecutionException ex) {
                    result.registerError(i, input.get(i).id() + ": " + ex.getCause());
                }
            }
            return result;
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(1, TimeUnit.SECONDS)) executor.shutdownNow();
            } catch (InterruptedException ex) {
                executor.shutdownNow();
                throw ex;
            }
        }
    }
}

