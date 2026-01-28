package com.example.telegram;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class ErrorHandler {
    private final Long managerId;

    public ErrorHandler(Long managerId) {
        this.managerId = managerId;
    }

    public void handleError(AbsSender sender, Long chatId, Exception exception) {
        exception.printStackTrace();
        if (chatId != null) {
            try {
                SendMessage message = SendMessage.builder()
                    .chatId(String.valueOf(chatId))
                    .text("Упс! Что-то пошло не так. Мы уже разбираемся. Попробуйте ещё раз чуть позже.")
                    .build();
                sender.execute(message);
            } catch (TelegramApiException ignored) {
                ignored.printStackTrace();
            }
        }

        if (managerId != null) {
            try {
                SendMessage message = SendMessage.builder()
                    .chatId(String.valueOf(managerId))
                    .text("Ошибка в боте: " + exception.getClass().getSimpleName() + " - " + exception.getMessage())
                    .build();
                sender.execute(message);
            } catch (TelegramApiException ignored) {
                ignored.printStackTrace();
            }
        }
    }
}
