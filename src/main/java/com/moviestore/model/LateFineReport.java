package com.moviestore.model;

import java.math.BigDecimal;

public class LateFineReport {
    private String title;
    private int totalLateFines;
    private BigDecimal totalFineAmount;
    private double avgDaysOverdue;

    public LateFineReport(String title, int totalLateFines, BigDecimal totalFineAmount, double avgDaysOverdue) {
        this.title = title;
        this.totalLateFines = totalLateFines;
        this.totalFineAmount = totalFineAmount;
        this.avgDaysOverdue = avgDaysOverdue;
    }

    public String getTitle() { return title; }
    public int getTotalLateFines() { return totalLateFines; }
    public BigDecimal getTotalFineAmount() { return totalFineAmount; }
    public double getAvgDaysOverdue() { return avgDaysOverdue; }
}