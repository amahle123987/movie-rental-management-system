package com.moviestore.model;

import java.math.BigDecimal;
import java.sql.Date;

public class OrderRental {
    // order_t fields
    private String orderId;
    private Date dateOfOrder;
    private String title;
    private String membershipId;
    private int quantity;
    private BigDecimal price;
    private String orderStatus;

    // rental_t fields
    private String rentalId;
    private Date dueDate;
    private String rentalStatus;
    private String staffId;

    public OrderRental(String orderId, Date dateOfOrder, String title, String membershipId,
                        int quantity, BigDecimal price, String orderStatus,
                        String rentalId, Date dueDate, String rentalStatus, String staffId) {
        this.orderId = orderId;
        this.dateOfOrder = dateOfOrder;
        this.title = title;
        this.membershipId = membershipId;
        this.quantity = quantity;
        this.price = price;
        this.orderStatus = orderStatus;
        this.rentalId = rentalId;
        this.dueDate = dueDate;
        this.rentalStatus = rentalStatus;
        this.staffId = staffId;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public Date getDateOfOrder() { return dateOfOrder; }
    public void setDateOfOrder(Date dateOfOrder) { this.dateOfOrder = dateOfOrder; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMembershipId() { return membershipId; }
    public void setMembershipId(String membershipId) { this.membershipId = membershipId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public String getRentalId() { return rentalId; }
    public void setRentalId(String rentalId) { this.rentalId = rentalId; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public String getRentalStatus() { return rentalStatus; }
    public void setRentalStatus(String rentalStatus) { this.rentalStatus = rentalStatus; }
    
    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
}