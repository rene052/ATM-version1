package com.atm.access;

import com.atm.storage.Repository;
import java.util.Scanner;

public class AdminConsole {
    private final Repository data;

    public AdminConsole(Repository data) {
        this.data = data;
    }

    public void engage(Scanner sc) {
        System.out.print("Enter Technician ID: ");
        String id = sc.next();
        System.out.print("Enter PIN: ");
        String pin = sc.next();
        
        System.out.println("\nVerifying technician credentials...");
        if (data.verifyTech(id, pin)) {
            System.out.println("\u2713 Technician authentication successful!\n");
            
            boolean techSession = true;
            while (techSession) {
                System.out.println("=== TECHNICIAN MENU ===");
                System.out.println("1. View ATM Status");
                System.out.println("2. View Maintenance Required");
                System.out.println("3. View Paper Count");
                System.out.println("4. Logout");
                System.out.print("Select option: ");
                String choice = sc.next();
                
                switch (choice) {
                    case "1":
                        displayATMStatus();
                        break;
                    case "2":
                        displayMaintenanceReport();
                        break;
                    case "3":
                        displayPaperCount();
                        break;
                    case "4":
                        System.out.println("\nLogging out technician...");
                        techSession = false;
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.\n");
                }
            }
            System.out.println("Returning to main menu...\n");
        } else {
            System.out.println("\u274c Access Denied. Invalid Technician ID or PIN.\n");
        }
    }
    
    private void displayATMStatus() {
        System.out.println("\n=== ATM STATUS REPORT ===");
        System.out.println("Vault Level: $" + String.format("%.2f", data.getMachineFunds()));
        System.out.println("System Status: \u2713 OK");
        System.out.println("Cash Dispenser: \u2713 Operational");
        System.out.println("Card Reader: \u2713 Operational");
        System.out.println("Network Connection: \u2713 Connected");
        System.out.println("Last Reboot: 2026-02-01 08:00 AM");
        System.out.println("Uptime: 3 days 16 hours\n");
    }
    
    private void displayMaintenanceReport() {
        System.out.println("\n=== MAINTENANCE REPORT ===");
        System.out.println("Scheduled Maintenance: None required");
        System.out.println("\nLast Maintenance:");
        System.out.println("  - Cash Refill: 2026-01-30");
        System.out.println("  - Filter Replacement: 2026-01-15");
        System.out.println("  - Software Update: 2026-01-20");
        System.out.println("\nNext Scheduled Maintenance: 2026-03-30\n");
    }
    
    private void displayPaperCount() {
        int paperCount = data.getPaperCount();
        System.out.println("\n=== PAPER COUNT REPORT ===");
        System.out.println("Remaining Receipt Paper Rolls: " + paperCount);
        if (paperCount > 200) {
            System.out.println("Status: \u2713 GOOD (Sufficient supply)");
        } else if (paperCount > 50) {
            System.out.println("Status: \u26a0 WARNING (Low supply)");
        } else {
            System.out.println("Status: \u274c CRITICAL (Urgent refill needed!)");
        }
        System.out.println("\nRecommended Action: Refill when count drops below 50\n");
    }
}
