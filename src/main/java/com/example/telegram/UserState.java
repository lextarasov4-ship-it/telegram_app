package com.example.telegram;

public class UserState {
    public enum Step {
        IDLE,
        WAITING_DATE,
        WAITING_AGE,
        WAITING_GUESTS,
        WAITING_CONFIRM
    }

    private Step step = Step.IDLE;
    private String eventName;
    private String eventDate;
    private String childAge;
    private String guestsCount;

    public Step getStep() {
        return step;
    }

    public void setStep(Step step) {
        this.step = step;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getEventDate() {
        return eventDate;
    }

    public void setEventDate(String eventDate) {
        this.eventDate = eventDate;
    }

    public String getChildAge() {
        return childAge;
    }

    public void setChildAge(String childAge) {
        this.childAge = childAge;
    }

    public String getGuestsCount() {
        return guestsCount;
    }

    public void setGuestsCount(String guestsCount) {
        this.guestsCount = guestsCount;
    }

    public void reset() {
        step = Step.IDLE;
        eventName = null;
        eventDate = null;
        childAge = null;
        guestsCount = null;
    }
}
