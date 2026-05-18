package com.banking.concurrency;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import com.banking.service.Bank;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;

public class SimulationEngine {
    private final Bank bank;
    private final TransactionProcessor processor;
    private final int accountCount;
    private final int transactionCount;
    private final Random random;

    public SimulationEngine(Bank bank, TransactionProcessor processor, int accountCount, int transactionCount) {
        this.bank = bank;
        this.processor = processor;
        this.accountCount = accountCount;
        this.transactionCount = transactionCount;
        this.random = new Random();
    }

    public void setupAccounts() {
        for (int i = 1; i <= accountCount; i++) {
            String accountId = String.format("ACC-%04d", i);
            BigDecimal initialBalance = BigDecimal.valueOf(random.nextDouble() * 10000 + 1000)
                    .setScale(2, RoundingMode.HALF_UP);
            bank.addAccount(new Account(accountId, "User" + i, initialBalance));
        }
        System.out.println("Initialized " + accountCount + " accounts.");
    }

    public void runSimulation() throws InterruptedException {
        System.out.println("Starting simulation with " + transactionCount + " transactions...");
        List<Account> accounts = new ArrayList<>(bank.getAllAccounts());
        CountDownLatch latch = new CountDownLatch(1);
        
        long startTime = System.currentTimeMillis();
        
        Thread producerThread = new Thread(() -> {
            for (int i = 0; i < transactionCount; i++) {
                Transaction tx = generateRandomTransaction(accounts);
                processor.submitTransaction(tx);
            }
            latch.countDown();
        }, "SimulationProducer");
        
        producerThread.start();
        latch.await();
        
        // Wait for processor queue to empty
        Thread.sleep(1500); // Simple buffer wait
        
        long endTime = System.currentTimeMillis();
        System.out.println("Simulation completed in " + (endTime - startTime) + " ms");
    }

    private Transaction generateRandomTransaction(List<Account> accounts) {
        int typeIndex = random.nextInt(100);
        TransactionType type;
        
        // 60% transfers, 20% deposits, 20% withdrawals
        if (typeIndex < 60) type = TransactionType.TRANSFER;
        else if (typeIndex < 80) type = TransactionType.DEPOSIT;
        else type = TransactionType.WITHDRAW;

        Account source = accounts.get(random.nextInt(accounts.size()));
        Account dest = accounts.get(random.nextInt(accounts.size()));
        while (source.equals(dest) && type == TransactionType.TRANSFER) {
            dest = accounts.get(random.nextInt(accounts.size()));
        }

        BigDecimal amount = BigDecimal.valueOf(random.nextDouble() * 500 + 10)
                .setScale(2, RoundingMode.HALF_UP);
        
        // Sometimes generate huge withdrawal to trigger fraud detection
        if (type == TransactionType.WITHDRAW && random.nextInt(100) > 95) {
            amount = BigDecimal.valueOf(20000); 
        }

        switch (type) {
            case DEPOSIT:
                return new Transaction(null, dest.getAccountId(), amount, type);
            case WITHDRAW:
                return new Transaction(source.getAccountId(), null, amount, type);
            default:
                return new Transaction(source.getAccountId(), dest.getAccountId(), amount, type);
        }
    }
}
