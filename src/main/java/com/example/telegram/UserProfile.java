package com.example.telegram;

public record UserProfile(long chatId, String name, String phone) {
    public boolean hasName() {
        return name != null && !name.isBlank();
    }

    public boolean hasPhone() {
        return phone != null && !phone.isBlank();
    }
}
