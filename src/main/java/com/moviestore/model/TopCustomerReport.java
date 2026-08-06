package com.moviestore.model;

import java.math.BigDecimal;

public class TopCustomerReport {
    private String customerId;
    private String customerName;
    private String customerSurname;
    private int totalOrders;
    private BigDecimal totalSpent;

    public TopCustomerReport(String customerId, String customerName, String customerSurname,
                              int totalOrders, BigDecimal totalSpent) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerSurname = customerSurname;
        this.totalOrders = totalOrders;
        this.totalSpent = totalSpent;
    }

    public String getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getCustomerSurname() { return customerSurname; }
    public int getTotalOrders() { return totalOrders; }
    public BigDecimal getTotalSpent() { return totalSpent; }
}