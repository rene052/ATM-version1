package com.atm.storage;

import com.atm.models.Account;
import com.atm.models.Technician;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Repository {
    private List<Account> accounts = new ArrayList<>();
    private List<Technician> technicians = new ArrayList<>();
    private double machineFunds;
    private int paperCount;
    private final String FILE = "database.json";

    public void load() {
        try {
            String content = new String(Files.readAllBytes(Paths.get(FILE)));
            parseJson(content);
        } catch (IOException e) {
            machineFunds = 0;
        }
    }

    private void parseJson(String json) {
        String accSection = extractBlock(json, "accounts");
        String[] accObjs = accSection.split("\\},\\s*\\{");
        for (String s : accObjs) {
            accounts.add(new Account(
                    getValue(s, "uid"),
                    getValue(s, "pin"),
                    Double.parseDouble(getValue(s, "balance"))
            ));
        }

        String techSection = extractBlock(json, "admins");
        String[] techObjs = techSection.split("\\},\\s*\\{");
        for (String s : techObjs) {
            technicians.add(new Technician(
                    getValue(s, "uid"),
                    getValue(s, "pin")
            ));
        }

        String funds = getValue(json, "machine_balance");
        machineFunds = funds.isEmpty() ? 0 : Double.parseDouble(funds);
        
        String papers = getValue(json, "paper_count");
        paperCount = papers.isEmpty() ? 0 : Integer.parseInt(papers);
    }

    public void persist() {
        StringBuilder sb = new StringBuilder("{\n  \"accounts\": [\n");
        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            sb.append("    { \"uid\": \"").append(a.getUid())
                    .append("\", \"pin\": \"").append(a.getPin())
                    .append("\", \"balance\": ").append(a.getBalance()).append(" }");
            if (i < accounts.size() - 1) sb.append(",\n");
        }
        sb.append("\n  ],\n  \"admins\": [\n");
        for (int i = 0; i < technicians.size(); i++) {
            Technician t = technicians.get(i);
            sb.append("    { \"uid\": \"").append(t.getUid())
                    .append("\", \"pin\": \"").append(t.getPin()).append("\" }");
            if (i < technicians.size() - 1) sb.append(",\n");
        }
        sb.append("\n  ],\n  \"machine_balance\": ").append(machineFunds).append(",\n  \"paper_count\": ").append(paperCount).append("\n}");
        try { Files.write(Paths.get(FILE), sb.toString().getBytes()); } catch (Exception e) {}
    }

    private String extractBlock(String src, String key) {
        int s = src.indexOf("\"" + key + "\": [");
        if (s == -1) return "";
        s = src.indexOf("[", s) + 1;
        int e = src.indexOf("]", s);
        return src.substring(s, e).replace("\n", "").trim();
    }

    private String getValue(String src, String key) {
        String tag = "\"" + key + "\":";
        int s = src.indexOf(tag);
        if (s == -1) return "";
        s += tag.length();
        while (s < src.length() && Character.isWhitespace(src.charAt(s))) s++;
        int e = src.indexOf(",", s);
        if (e == -1) e = src.indexOf("}", s);
        if (e == -1) e = src.length();
        String val = src.substring(s, e).trim();
        if (val.startsWith("\"") && val.endsWith("\"")) {
            return val.substring(1, val.length() - 1);
        }
        return val;
    }

    public Account findAccount(String u, String p) {
        return accounts.stream().filter(a -> a.getUid().equals(u) && a.getPin().equals(p)).findFirst().orElse(null);
    }

    public Account findAccountById(String u) {
        return accounts.stream().filter(a -> a.getUid().equals(u)).findFirst().orElse(null);
    }

    public boolean verifyTech(String u, String p) {
        return technicians.stream().anyMatch(t -> t.getUid().equals(u) && t.getPin().equals(p));
    }

    public double getMachineFunds() {
        return machineFunds;
    }

    public void dispense(double amount) {
        machineFunds -= amount;
    }

    public void collect(double amount) {
        machineFunds += amount;
    }

    public int getPaperCount() {
        return paperCount;
    }

    public void usePaper() {
        if (paperCount > 0) {
            paperCount--;
        }
    }
}
