package com.example.telegram;

public class UserState {
    public enum Step {
        IDLE,
        CHOOSING_TARIFF,
        ENTERING_NAME,
        ENTERING_PHONE,
        CONFIRMING,
        CANCELLED
    }

    private Step step = Step.IDLE;
    private String tariffName;
    private String customerName;
    private String phoneNumber;

    public Step getStep() {
        return step;
    }

    public void setStep(Step step) {
        this.step = step;
    }

    public String getTariffName() {
        return tariffName;
    }

    public void setTariffName(String tariffName) {
        this.tariffName = tariffName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void reset() {
        step = Step.IDLE;
        tariffName = null;
        customerName = null;
        phoneNumber = null;
    }
}
