package com.atm.models;

public class Technician {
    private String uid;
    private String pin;

    public Technician(String uid, String pin) {
        this.uid = uid;
        this.pin = pin;
    }

    public String getUid() { return uid; }
    public String getPin() { return pin; }
}
