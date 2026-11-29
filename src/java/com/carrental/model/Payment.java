package com.carrental.model;

import java.sql.Timestamp;

public class Payment {
    private int id, rentalId, userId;
    private long amount;
    private String paymentMethod, transactionCode, status, customerName, carName, rentalStatus;
    private Timestamp createdAt, paidAt;
    public int getId(){return id;} public void setId(int v){id=v;}
    public int getRentalId(){return rentalId;} public void setRentalId(int v){rentalId=v;}
    public int getUserId(){return userId;} public void setUserId(int v){userId=v;}
    public long getAmount(){return amount;} public void setAmount(long v){amount=v;}
    public String getPaymentMethod(){return paymentMethod;} public void setPaymentMethod(String v){paymentMethod=v;}
    public String getTransactionCode(){return transactionCode;} public void setTransactionCode(String v){transactionCode=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getCustomerName(){return customerName;} public void setCustomerName(String v){customerName=v;}
    public String getCarName(){return carName;} public void setCarName(String v){carName=v;}
    public String getRentalStatus(){return rentalStatus;} public void setRentalStatus(String v){rentalStatus=v;}
    public Timestamp getCreatedAt(){return createdAt;} public void setCreatedAt(Timestamp v){createdAt=v;}
    public Timestamp getPaidAt(){return paidAt;} public void setPaidAt(Timestamp v){paidAt=v;}
}
