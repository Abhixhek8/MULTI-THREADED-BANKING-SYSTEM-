package com.banking.util;

import com.banking.model.Transaction;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class AuditLogger {
    private static final AuditLogger INSTANCE = new AuditLogger();
    private final BlockingQueue<String> logQueue;
    private final AtomicBoolean isRunning;
    private Thread loggingThread;
    private static final String LOG_FILE = "logs/transactions.log";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private AuditLogger() {
        this.logQueue = new LinkedBlockingQueue<>();
        this.isRunning = new AtomicBoolean(false);
    }

    public static AuditLogger getInstance() {
        return INSTANCE;
    }

    public void start() {
        if (isRunning.compareAndSet(false, true)) {
            File logDir = new File("logs");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }

            loggingThread = new Thread(() -> {
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOG_FILE, true))) {
                    while (isRunning.get() || !logQueue.isEmpty()) {
                        String logEntry = logQueue.poll(1, java.util.concurrent.TimeUnit.SECONDS);
                        if (logEntry != null) {
                            writer.write(logEntry);
                            writer.newLine();
                            writer.flush();
                        }
                    }
                } catch (IOException | InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.err.println("Logger thread interrupted or IO exception: " + e.getMessage());
                }
            }, "AuditLogger-Thread");
            loggingThread.start();
        }
    }

    public void stop() {
        isRunning.set(false);
        if (loggingThread != null) {
            try {
                loggingThread.join(2000); // Wait up to 2 seconds for queue to empty
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void logTransaction(Transaction tx, String threadName) {
        String logEntry = String.format("[%s] [Thread: %s] %s",
                tx.getTimestamp().format(FORMATTER), threadName, tx.toString());
        logQueue.offer(logEntry);
    }
}
