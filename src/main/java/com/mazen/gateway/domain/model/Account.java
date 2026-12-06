package com.mazen.gateway.domain.model;

public class Account {

    private final String key;
    private final String owner;
    private final int requestsPerMinute;
    private final double budget;
    private double spent;

    public Account(String key, String owner, int requestsPerMinute, double budget) {
        this.key = key;
        this.owner = owner;
        this.requestsPerMinute = requestsPerMinute;
        this.budget = budget;
    }

    public String getKey() {
        return key;
    }

    public String getOwner() {
        return owner;
    }

    public int getRequestsPerMinute() {
        return requestsPerMinute;
    }

    public double getBudget() {
        return budget;
    }

    public synchronized double getSpent() {
        return spent;
    }

    public synchronized void addSpent(double amount) {
        this.spent += amount;
    }

    public synchronized boolean hasBudgetLeft() {
        return spent < budget;
    }
}