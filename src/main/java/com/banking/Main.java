package com.banking;

import com.banking.concurrency.InterestCalculator;
import com.banking.concurrency.SimulationEngine;
import com.banking.concurrency.TransactionProcessor;
import com.banking.model.Account;
import com.banking.service.Bank;
import com.banking.util.AuditLogger;

import java.math.BigDecimal;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("======================================");
        System.out.println("  MultiThreaded Banking System  ");
        System.out.println("======================================");

        AuditLogger.getInstance().start();
        Bank bank = new Bank();
        TransactionProcessor processor = new TransactionProcessor(bank, 10); // 10 worker threads
        processor.start();
        
        InterestCalculator interestCalculator = new InterestCalculator(bank, processor);
        // We will start interest calculator in the background
        interestCalculator.start();

        SimulationEngine simulation = new SimulationEngine(bank, processor, 50, 2000);
        simulation.setupAccounts();

        Scanner scanner = new Scanner(System.in);
        boolean exit = false;

        while (!exit) {
            System.out.println("\n--- CLI Menu ---");
            System.out.println("1. Run Transaction Simulation (2000 txns)");
            System.out.println("2. View Analytics Dashboard");
            System.out.println("3. Print Account Statement");
            System.out.println("4. Exit");
            System.out.print("Select an option: ");
            
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    try {
                        simulation.runSimulation();
                    } catch (InterruptedException e) {
                        System.err.println("Simulation interrupted.");
                    }
                    break;
                case "2":
                    printAnalytics(bank, processor);
                    break;
                case "3":
                    System.out.print("Enter Account ID (e.g., ACC-0001): ");
                    String accId = scanner.nextLine();
                    printStatement(bank, accId);
                    break;
                case "4":
                    exit = true;
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }

        System.out.println("Shutting down services...");
        interestCalculator.stop();
        processor.stop();
        AuditLogger.getInstance().stop();
        System.out.println("Shutdown complete.");
    }

    private static void printAnalytics(Bank bank, TransactionProcessor processor) {
        System.out.println("\n--- Analytics Dashboard ---");
        System.out.println("Total Accounts: " + bank.getAllAccounts().size());
        
        BigDecimal totalBankBalance = BigDecimal.ZERO;
        for (Account acc : bank.getAllAccounts()) {
            totalBankBalance = totalBankBalance.add(acc.getBalance());
        }
        
        System.out.println("Total Bank Balance: $" + totalBankBalance);
        System.out.println("Transactions Processed: " + processor.getProcessedCount());
        System.out.println("Failed Transactions: " + processor.getFailedCount());
    }

    private static void printStatement(Bank bank, String accountId) {
        Account account = bank.getAccount(accountId);
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        System.out.println("\n--- Statement for " + accountId + " ---");
        System.out.println("Holder: " + account.getHolderName());
        System.out.println("Current Balance: $" + account.getBalance());
        System.out.println("Recent Transactions:");
        // Avoid concurrent modification if modified during iteration
        synchronized (account.getHistory()) {
            int count = 0;
            for (int i = account.getHistory().size() - 1; i >= 0 && count < 10; i--) {
                System.out.println(account.getHistory().get(i));
                count++;
            }
        }
    }
}
