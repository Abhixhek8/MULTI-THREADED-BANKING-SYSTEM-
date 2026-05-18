package com.banking.concurrency;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import com.banking.service.Bank;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class InterestCalculator {
    private final Bank bank;
    private final TransactionProcessor processor;
    private final ScheduledExecutorService scheduler;
    private static final BigDecimal INTEREST_RATE = new BigDecimal("0.05"); // 5%

    public InterestCalculator(Bank bank, TransactionProcessor processor) {
        this.bank = bank;
        this.processor = processor;
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    public void start() {
        scheduler.scheduleAtFixedRate(this::calculateAndApplyInterest, 10, 30, TimeUnit.SECONDS);
    }

    private void calculateAndApplyInterest() {
        System.out.println("\n[InterestCalculator] Running scheduled interest calculation...");
        for (Account account : bank.getAllAccounts()) {
            account.getLock().lock();
            try {
                BigDecimal balance = account.getBalance();
                if (balance.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal interest = balance.multiply(INTEREST_RATE).setScale(2, RoundingMode.HALF_UP);
                    Transaction tx = new Transaction(null, account.getAccountId(), interest, TransactionType.INTEREST);
                    processor.submitTransaction(tx);
                }
            } finally {
                account.getLock().unlock();
            }
        }
    }

    public void stop() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(2, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
        }
    }
}
