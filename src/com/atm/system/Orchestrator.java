package com.atm.system;

import com.atm.access.AdminConsole;
import com.atm.access.ClientConsole;
import com.atm.storage.Repository;
import java.util.Scanner;

public class Orchestrator {
    private final Repository repo;
    private final Scanner scanner;

    public Orchestrator() {
        this.repo = new Repository();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        repo.load();
        
        boolean active = true;
        while (active) {
            System.out.println("=== MAIN MENU ===");
            System.out.println("1. Login User\n2. Login Tech\n3. Exit");
            System.out.print("Select option: ");
            String choice = scanner.next();
            
            if (choice.equals("1")) {
                System.out.println("\nAttempting user login...");
                new ClientConsole(repo).engage(scanner);
            } else if (choice.equals("2")) {
                System.out.println("\nAttempting technician login...");
                new AdminConsole(repo).engage(scanner);
            } else if (choice.equals("3")) {
                System.out.println("\nSaving data and exiting...");
                repo.persist();
                System.out.println("Data saved. Thank you for using ATM System. Goodbye!");
                active = false;
            } else {
                System.out.println("Invalid option. Please try again.\n");
            }
        }
    }
}
