package com.example.telegram;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;

public class EventBot extends TelegramLongPollingBot {
    private final String botUsername;
    private final UpdateRouter updateRouter;

    public EventBot(String token, String botUsername, UpdateRouter updateRouter) {
        super(token);
        this.botUsername = botUsername;
        this.updateRouter = updateRouter;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {
        updateRouter.route(this, update);
    }
}
