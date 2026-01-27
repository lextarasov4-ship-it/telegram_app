package com.example.telegram;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class Main {
    public static void main(String[] args) throws Exception {
        String botToken = System.getenv("BOT_TOKEN");
        String botUsername = System.getenv("BOT_USERNAME");
        String managerIdValue = System.getenv("MANAGER_ID");

        if (botToken == null || botToken.isBlank()) {
            throw new IllegalStateException("BOT_TOKEN env var is required");
        }
        if (botUsername == null || botUsername.isBlank()) {
            throw new IllegalStateException("BOT_USERNAME env var is required");
        }
        if (managerIdValue == null || managerIdValue.isBlank()) {
            throw new IllegalStateException("MANAGER_ID env var is required");
        }

        long managerId = Long.parseLong(managerIdValue);
        TariffService tariffService = new TariffService();
        RequestService requestService = new RequestService(managerId);
        RequestStore requestStore = new RequestStore();
        ErrorHandler errorHandler = new ErrorHandler(managerId);
        EventBot bot = new EventBot(botToken, botUsername, tariffService, requestService, requestStore, errorHandler);

        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        botsApi.registerBot(bot);
    }
}
