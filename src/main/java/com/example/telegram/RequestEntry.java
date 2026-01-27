package com.example.telegram;

import java.time.Instant;

public class RequestEntry {
    public enum Status {
        NEW,
        IN_PROGRESS,
        CANCELLED
    }

    private final long id;
    private final long chatId;
    private final String customerName;
    private final String phoneNumber;
    private final String tariffName;
    private final int price;
    private final Instant createdAt;
    private Status status;

    public RequestEntry(long id,
                        long chatId,
                        String customerName,
                        String phoneNumber,
                        String tariffName,
                        int price) {
        this.id = id;
        this.chatId = chatId;
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.tariffName = tariffName;
        this.price = price;
        this.createdAt = Instant.now();
        this.status = Status.NEW;
    }

    public long getId() {
        return id;
    }

    public long getChatId() {
        return chatId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getTariffName() {
        return tariffName;
    }

    public int getPrice() {
        return price;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
