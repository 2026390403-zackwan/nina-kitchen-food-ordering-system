package com.foodorder.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Payment {
    private int paymentId;
    private int orderId;
    private LocalDate paymentDate;
    private LocalTime paymentTime;
    private String paymentMethod;
    private String paymentStatus;

    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public LocalTime getPaymentTime() { return paymentTime; }
    public void setPaymentTime(LocalTime paymentTime) { this.paymentTime = paymentTime; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
}
