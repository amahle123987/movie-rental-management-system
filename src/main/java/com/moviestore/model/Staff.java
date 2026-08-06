package com.moviestore.model;

import java.sql.Date;

public class Staff {
    private String staffId;
    private String staffName;
    private String staffSurname;
    private String role; // "Manager", "Cashier", "Supporter"
    private Date hireDate;

    // Role-specific fields — only the relevant one(s) get set, depending on role
    private Integer cashierNumber;      // Cashier
    private String managerId;           // Manager
    private String department;          // Manager
    private Boolean availability;       // Supporter

    public Staff(String staffId, String staffName, String staffSurname, String role, Date hireDate) {
        this.staffId = staffId;
        this.staffName = staffName;
        this.staffSurname = staffSurname;
        this.role = role;
        this.hireDate = hireDate;
    }

    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }

    public String getStaffName() { return staffName; }
    public void setStaffName(String staffName) { this.staffName = staffName; }

    public String getStaffSurname() { return staffSurname; }
    public void setStaffSurname(String staffSurname) { this.staffSurname = staffSurname; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Date getHireDate() { return hireDate; }
    public void setHireDate(Date hireDate) { this.hireDate = hireDate; }

    public Integer getCashierNumber() { return cashierNumber; }
    public void setCashierNumber(Integer cashierNumber) { this.cashierNumber = cashierNumber; }

    public String getManagerId() { return managerId; }
    public void setManagerId(String managerId) { this.managerId = managerId; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Boolean getAvailability() { return availability; }
    public void setAvailability(Boolean availability) { this.availability = availability; }
}