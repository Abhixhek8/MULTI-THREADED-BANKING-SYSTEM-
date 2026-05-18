package com.banking;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import com.banking.service.Bank;
import com.banking.util.AuditLogger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BankConcurrencyTest {

    private Bank bank;

    @BeforeEach
    void setUp() {
        // Stop any background logger if it was running from other tests
        AuditLogger.getInstance().stop();
        bank = new Bank();
        bank.addAccount(new Account("ACC-1", "User 1", new BigDecimal("1000")));
        bank.addAccount(new Account("ACC-2", "User 2", new BigDecimal("1000")));
    }

    @AfterEach
    void tearDown() {
        AuditLogger.getInstance().stop();
    }

    @Test
    void testConcurrentTransfersAvoidDeadlock() throws InterruptedException {
        int threads = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            final int index = i;
            executor.submit(() -> {
                try {
                    if (index % 2 == 0) {
                        Transaction tx = new Transaction("ACC-1", "ACC-2", new BigDecimal("10"), TransactionType.TRANSFER);
                        bank.processTransaction(tx);
                    } else {
                        Transaction tx = new Transaction("ACC-2", "ACC-1", new BigDecimal("10"), TransactionType.TRANSFER);
                        bank.processTransaction(tx);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();
        executor.awaitTermination(2, TimeUnit.SECONDS);

        // Since we did 50 transfers A->B and 50 transfers B->A of the same amount, balances should be unchanged
        assertEquals(new BigDecimal("1000"), bank.getAccount("ACC-1").getBalance());
        assertEquals(new BigDecimal("1000"), bank.getAccount("ACC-2").getBalance());
    }
}
