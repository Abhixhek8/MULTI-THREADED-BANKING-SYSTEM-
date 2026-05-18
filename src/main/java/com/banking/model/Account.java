package com.banking.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class Account {
    private final String accountId;
    private final String holderName;
    private BigDecimal balance;
    private final ReentrantLock lock;
    private final List<Transaction> history;

    public Account(String accountId, String holderName, BigDecimal initialBalance) {
        this.accountId = accountId;
        this.holderName = holderName;
        this.balance = initialBalance;
        this.lock = new ReentrantLock();
        this.history = Collections.synchronizedList(new ArrayList<>());
    }

    public String getAccountId() { return accountId; }
    public String getHolderName() { return holderName; }
    public BigDecimal getBalance() { return balance; }
    public ReentrantLock getLock() { return lock; }
    public List<Transaction> getHistory() { return history; }

    public void deposit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (balance.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }
        balance = balance.subtract(amount);
    }

    public void addTransactionToHistory(Transaction transaction) {
        history.add(transaction);
    }
}
