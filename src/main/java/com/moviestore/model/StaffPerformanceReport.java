package com.moviestore.model;

import java.math.BigDecimal;

public class StaffPerformanceReport {
    private String staffId;
    private String staffName;
    private String staffSurname;
    private String role;
    private int totalRentalsHandled;
    private BigDecimal totalRevenue;
    private BigDecimal avgPaymentAmount;

    public StaffPerformanceReport(String staffId, String staffName, String staffSurname, String role,
                                   int totalRentalsHandled, BigDecimal totalRevenue, BigDecimal avgPaymentAmount) {
        this.staffId = staffId;
        this.staffName = staffName;
        this.staffSurname = staffSurname;
        this.role = role;
        this.totalRentalsHandled = totalRentalsHandled;
        this.totalRevenue = totalRevenue;
        this.avgPaymentAmount = avgPaymentAmount;
    }

    public String getStaffId() { return staffId; }
    public String getStaffName() { return staffName; }
    public String getStaffSurname() { return staffSurname; }
    public String getRole() { return role; }
    public int getTotalRentalsHandled() { return totalRentalsHandled; }
    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public BigDecimal getAvgPaymentAmount() { return avgPaymentAmount; }
}