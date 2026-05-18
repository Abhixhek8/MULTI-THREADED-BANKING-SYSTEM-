package com.banking;

import com.banking.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account("ACC-001", "Test User", new BigDecimal("1000.00"));
    }

    @Test
    void testDeposit() {
        account.deposit(new BigDecimal("500.00"));
        assertEquals(new BigDecimal("1500.00"), account.getBalance());
    }

    @Test
    void testDepositNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(new BigDecimal("-100.00")));
    }

    @Test
    void testWithdraw() {
        account.withdraw(new BigDecimal("200.00"));
        assertEquals(new BigDecimal("800.00"), account.getBalance());
    }

    @Test
    void testWithdrawInsufficientFunds() {
        assertThrows(IllegalStateException.class, () -> account.withdraw(new BigDecimal("1500.00")));
    }
}
