package com.moviestore.model;

import java.sql.Date;

public class Customer {
    private String customerId;
    private String customerName;
    private String customerSurname;
    private String customerIdNumber;
    private String customerGender;
    private String customerEmail;
    private Date dob;

    public Customer(String customerId, String customerName, String customerSurname,
                     String customerIdNumber, String customerGender, String customerEmail, Date dob) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerSurname = customerSurname;
        this.customerIdNumber = customerIdNumber;
        this.customerGender = customerGender;
        this.customerEmail = customerEmail;
        this.dob = dob;
    }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerSurname() { return customerSurname; }
    public void setCustomerSurname(String customerSurname) { this.customerSurname = customerSurname; }

    public String getCustomerIdNumber() { return customerIdNumber; }
    public void setCustomerIdNumber(String customerIdNumber) { this.customerIdNumber = customerIdNumber; }

    public String getCustomerGender() { return customerGender; }
    public void setCustomerGender(String customerGender) { this.customerGender = customerGender; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public Date getDob() { return dob; }
    public void setDob(Date dob) { this.dob = dob; }
}