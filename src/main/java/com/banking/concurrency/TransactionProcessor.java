package com.banking.concurrency;

import com.banking.model.Transaction;
import com.banking.service.Bank;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class TransactionProcessor {
    private final Bank bank;
    private final BlockingQueue<Transaction> transactionQueue;
    private final ExecutorService executorService;
    private final AtomicBoolean isRunning;
    private final int threadCount;
    
    private final AtomicInteger processedCount = new AtomicInteger(0);
    private final AtomicInteger failedCount = new AtomicInteger(0);

    public TransactionProcessor(Bank bank, int threadCount) {
        this.bank = bank;
        this.transactionQueue = new LinkedBlockingQueue<>();
        this.threadCount = threadCount;
        this.executorService = Executors.newFixedThreadPool(threadCount);
        this.isRunning = new AtomicBoolean(false);
    }

    public void start() {
        if (isRunning.compareAndSet(false, true)) {
            for (int i = 0; i < threadCount; i++) {
                executorService.submit(this::processLoop);
            }
        }
    }

    public void submitTransaction(Transaction transaction) {
        if (isRunning.get()) {
            transactionQueue.offer(transaction);
        }
    }

    private void processLoop() {
        while (isRunning.get() || !transactionQueue.isEmpty()) {
            try {
                Transaction tx = transactionQueue.poll(100, TimeUnit.MILLISECONDS);
                if (tx != null) {
                    bank.processTransaction(tx);
                    processedCount.incrementAndGet();
                    if (tx.getStatus() == com.banking.model.TransactionStatus.FAILED) {
                        failedCount.incrementAndGet();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void stop() {
        isRunning.set(false);
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public int getProcessedCount() { return processedCount.get(); }
    public int getFailedCount() { return failedCount.get(); }
}
