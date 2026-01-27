package com.example.telegram;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class RequestService {
    private final long managerId;

    public RequestService(long managerId) {
        this.managerId = managerId;
    }

    public void sendRequestToManager(AbsSender sender, long clientId, String clientName, UserState state, Tariff tariff)
        throws TelegramApiException {
        String text = "Новая заявка от клиента\n"
            + "Клиент: " + clientName + " (" + clientId + ")\n"
            + "Мероприятие: " + state.getEventName() + "\n"
            + "Дата: " + state.getEventDate() + "\n"
            + "Возраст ребёнка: " + state.getChildAge() + "\n"
            + "Количество гостей: " + state.getGuestsCount() + "\n"
            + "Цена: " + tariff.getPrice() + " ₽";

        SendMessage message = SendMessage.builder()
            .chatId(String.valueOf(managerId))
            .text(text)
            .build();
        sender.execute(message);
    }
}
