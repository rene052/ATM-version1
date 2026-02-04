package com.atm.models;

public class Account {
    private String uid;
    private String pin;
    private double balance;

    public Account(String uid, String pin, double balance) {
        this.uid = uid;
        this.pin = pin;
        this.balance = balance;
    }

    public String getUid() { return uid; }
    public String getPin() { return pin; }
    public double getBalance() { return balance; }

    public void modifyBalance(double amount) {
        this.balance += amount;
    }
}
