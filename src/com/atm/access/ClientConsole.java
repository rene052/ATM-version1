package com.atm.access;

import com.atm.models.Account;
import com.atm.storage.Repository;
import java.util.Scanner;

public class ClientConsole {
    private final Repository data;

    public ClientConsole(Repository data) {
        this.data = data;
    }

    public void engage(Scanner sc) {
        System.out.print("Enter User ID: ");
        String id = sc.next();
        System.out.print("Enter PIN: ");
        String pin = sc.next();
        
        System.out.println("\nVerifying credentials...");
        Account acc = data.findAccount(id, pin);
        if (acc == null) {
            System.out.println("\u274c Authentication failed. Invalid User ID or PIN.\n");
            return;
        }
        
        System.out.println("\u2713 Login successful! Welcome, " + id + "\n");

        boolean sess = true;
        while (sess) {
            System.out.println("=== CLIENT MENU ===");
            System.out.println("1. Withdraw\n2. Deposit\n3. Transfer\n4. Check Balance\n5. Logout");
            System.out.print("Select option: ");
            switch (sc.next()) {
                case "1":
                    System.out.println("\nProcessing withdrawal...");
                    withdraw(sc, acc);
                    break;
                case "2":
                    System.out.println("\nProcessing deposit...");
                    deposit(sc, acc);
                    break;
                case "3":
                    System.out.println("\nProcessing transfer...");
                    transfer(sc, acc);
                    break;
                case "4":
                    System.out.println("\nRetrieving account balance...");
                    System.out.println("Current Balance: $" + String.format("%.2f", acc.getBalance()) + "\n");
                    break;
                case "5":
                    System.out.println("\nLogging out...");
                    sess = false;
                    break;
                default:
                    System.out.println("Invalid option. Please try again.\n");
            }
        }
        System.out.println("Saving your changes...");
        data.persist();
        System.out.println("Changes saved. Returning to main menu...\n");
    }

    private void deposit(Scanner sc, Account acc) {
        System.out.print("Enter deposit amount: $");
        double v = sc.nextDouble();
        
        System.out.println("Validating deposit request...");
        if (v <= 0) {
            System.out.println("\u274c Invalid amount. Amount must be greater than zero.\n");
            return;
        }
        
        System.out.println("Processing deposit...");
        acc.modifyBalance(v);
        data.collect(v);
        System.out.println("\u2713 Deposit successful! Amount deposited: $" + String.format("%.2f", v));
        System.out.println("New balance: $" + String.format("%.2f", acc.getBalance()));
        printReceipt("DEPOSIT", acc.getUid(), v, acc.getBalance());
    }

    private void withdraw(Scanner sc, Account acc) {
        System.out.print("Enter withdrawal amount: $");
        double v = sc.nextDouble();
        
        System.out.println("Validating withdrawal request...");
        if (v <= 0) {
            System.out.println("\u274c Invalid amount. Amount must be greater than zero.\n");
            return;
        }
        
        if (v > acc.getBalance()) {
            System.out.println("\u274c Insufficient funds. Your balance: $" + String.format("%.2f", acc.getBalance()) + "\n");
            return;
        }
        
        if (v > data.getMachineFunds()) {
            System.out.println("\u274c ATM insufficient funds. Please try a smaller amount.\n");
            return;
        }
        
        System.out.println("Dispensing cash...");
        acc.modifyBalance(-v);
        data.dispense(v);
        System.out.println("\u2713 Withdrawal successful! Amount dispensed: $" + String.format("%.2f", v));
        System.out.println("New balance: $" + String.format("%.2f", acc.getBalance()));
        printReceipt("WITHDRAWAL", acc.getUid(), v, acc.getBalance());
    }

    private void transfer(Scanner sc, Account from) {
        System.out.print("Enter recipient User ID: ");
        String targetId = sc.next();
        
        System.out.println("Searching for recipient...");
        Account to = data.findAccountById(targetId);
        if (to == null) {
            System.out.println("\u274c User not found. Transfer cancelled.\n");
            return;
        }
        System.out.println("\u2713 Recipient found: " + targetId);
        
        System.out.print("Enter transfer amount: $");
        double v = sc.nextDouble();
        
        System.out.println("Validating transfer request...");
        if (v <= 0) {
            System.out.println("\u274c Invalid amount. Amount must be greater than zero.\n");
            return;
        }
        
        if (v > from.getBalance()) {
            System.out.println("\u274c Insufficient funds. Your balance: $" + String.format("%.2f", from.getBalance()) + "\n");
            return;
        }
        
        System.out.println("Processing transfer...");
        from.modifyBalance(-v);
        to.modifyBalance(v);
        System.out.println("\u2713 Transfer successful!");
        System.out.println("Amount transferred: $" + String.format("%.2f", v));
        System.out.println("Your new balance: $" + String.format("%.2f", from.getBalance()));
        printReceipt("TRANSFER", from.getUid(), v, from.getBalance());
    }
    
    private void printReceipt(String transactionType, String userId, double amount, double newBalance) {
        System.out.println("\n========== RECEIPT ==========");
        System.out.println("Transaction Type: " + transactionType);
        System.out.println("User ID: " + userId);
        System.out.println("Amount: $" + String.format("%.2f", amount));
        System.out.println("New Balance: $" + String.format("%.2f", newBalance));
        System.out.println("Date/Time: " + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("============================");
        System.out.println("\u2713 Receipt printed.\n");
        data.usePaper();
    }
}
