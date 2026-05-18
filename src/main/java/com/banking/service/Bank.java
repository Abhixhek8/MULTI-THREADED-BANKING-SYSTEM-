package com.banking.service;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.TransactionStatus;
import com.banking.util.AuditLogger;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class Bank {
    private final Map<String, Account> accounts;
    private final AuditLogger auditLogger;

    public Bank() {
        this.accounts = new ConcurrentHashMap<>();
        this.auditLogger = AuditLogger.getInstance();
    }

    public void addAccount(Account account) {
        accounts.put(account.getAccountId(), account);
    }

    public Account getAccount(String accountId) {
        return accounts.get(accountId);
    }

    public Collection<Account> getAllAccounts() {
        return accounts.values();
    }

    public void processTransaction(Transaction transaction) {
        try {
            switch (transaction.getType()) {
                case DEPOSIT:
                    handleDeposit(transaction);
                    break;
                case WITHDRAW:
                    handleWithdraw(transaction);
                    break;
                case TRANSFER:
                    handleTransfer(transaction);
                    break;
                case INTEREST:
                    handleDeposit(transaction); // Interest is essentially a deposit
                    break;
            }
        } catch (Exception e) {
            transaction.setStatus(TransactionStatus.FAILED);
            transaction.setFailureReason(e.getMessage());
        } finally {
            auditLogger.logTransaction(transaction, Thread.currentThread().getName());
        }
    }

    private void handleDeposit(Transaction tx) {
        Account dest = accounts.get(tx.getDestinationAccountId());
        if (dest == null) {
            throw new IllegalArgumentException("Destination account not found");
        }
        
        dest.getLock().lock();
        try {
            dest.deposit(tx.getAmount());
            tx.setStatus(TransactionStatus.SUCCESS);
            dest.addTransactionToHistory(tx);
        } finally {
            dest.getLock().unlock();
        }
    }

    private void handleWithdraw(Transaction tx) {
        Account source = accounts.get(tx.getSourceAccountId());
        if (source == null) {
            throw new IllegalArgumentException("Source account not found");
        }

        // Simple fraud detection: if withdrawal is > 10,000, flag it
        if (tx.getAmount().compareTo(new java.math.BigDecimal("10000")) > 0) {
            throw new SecurityException("Abnormal withdrawal detected. Transaction blocked.");
        }

        source.getLock().lock();
        try {
            source.withdraw(tx.getAmount());
            tx.setStatus(TransactionStatus.SUCCESS);
            source.addTransactionToHistory(tx);
        } finally {
            source.getLock().unlock();
        }
    }

    private void handleTransfer(Transaction tx) {
        Account source = accounts.get(tx.getSourceAccountId());
        Account dest = accounts.get(tx.getDestinationAccountId());

        if (source == null || dest == null) {
            throw new IllegalArgumentException("Source or Destination account not found");
        }
        
        if (source.getAccountId().equals(dest.getAccountId())) {
            throw new IllegalArgumentException("Cannot transfer to same account");
        }

        // To prevent deadlock, always lock the account with the "smaller" ID first
        Account firstLock = source.getAccountId().compareTo(dest.getAccountId()) < 0 ? source : dest;
        Account secondLock = source.getAccountId().compareTo(dest.getAccountId()) < 0 ? dest : source;

        firstLock.getLock().lock();
        try {
            secondLock.getLock().lock();
            try {
                source.withdraw(tx.getAmount());
                dest.deposit(tx.getAmount());
                tx.setStatus(TransactionStatus.SUCCESS);
                source.addTransactionToHistory(tx);
                dest.addTransactionToHistory(tx);
            } finally {
                secondLock.getLock().unlock();
            }
        } finally {
            firstLock.getLock().unlock();
        }
    }
}
