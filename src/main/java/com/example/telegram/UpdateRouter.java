package com.example.telegram;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.bots.AbsSender;

public class UpdateRouter {
    private final MessageHandler messageHandler;
    private final CallbackHandler callbackHandler;

    public UpdateRouter(MessageHandler messageHandler, CallbackHandler callbackHandler) {
        this.messageHandler = messageHandler;
        this.callbackHandler = callbackHandler;
    }

    public void route(AbsSender sender, Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            messageHandler.handle(sender, update.getMessage());
            return;
        }
        if (update.hasCallbackQuery()) {
            callbackHandler.handle(sender, update.getCallbackQuery());
        }
    }
}
