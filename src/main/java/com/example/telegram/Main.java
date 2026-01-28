package com.example.telegram;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class Main {
    public static void main(String[] args) throws Exception {
        String botToken = System.getenv("BOT_TOKEN");
        String botUsername = System.getenv("BOT_USERNAME");
        String managerIdValue = System.getenv("MANAGER_ID");
        String dbUrl = System.getenv("DB_URL");
        String dbUser = System.getenv("DB_USER");
        String dbPassword = System.getenv("DB_PASSWORD");

        if (botToken == null || botToken.isBlank()) {
            throw new IllegalStateException("BOT_TOKEN env var is required");
        }
        if (botUsername == null || botUsername.isBlank()) {
            throw new IllegalStateException("BOT_USERNAME env var is required");
        }
        if (managerIdValue == null || managerIdValue.isBlank()) {
            throw new IllegalStateException("MANAGER_ID env var is required");
        }
        if (dbUrl == null || dbUrl.isBlank()) {
            throw new IllegalStateException("DB_URL env var is required");
        }
        if (dbUser == null || dbUser.isBlank()) {
            throw new IllegalStateException("DB_USER env var is required");
        }
        if (dbPassword == null || dbPassword.isBlank()) {
            throw new IllegalStateException("DB_PASSWORD env var is required");
        }

        long managerId = Long.parseLong(managerIdValue);
        TariffService tariffService = new TariffService();
        RequestService requestService = new RequestService(managerId);
        RequestStore requestStore = new RequestStore();
        ErrorHandler errorHandler = new ErrorHandler(managerId);
        Database database = new Database(dbUrl, dbUser, dbPassword);
        UserProfileStore userProfileStore = new UserProfileStore(database.getDataSource());
        userProfileStore.ensureTables();
        UserStateStore userStateStore = new UserStateStore();
        UpdateRouter updateRouter = new UpdateRouter(
            new MessageHandler(tariffService, requestService, requestStore, userStateStore, userProfileStore, errorHandler),
            new CallbackHandler(tariffService, requestService, requestStore, userStateStore, userProfileStore, errorHandler)
        );
        EventBot bot = new EventBot(botToken, botUsername, updateRouter);

        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        botsApi.registerBot(bot);
    }
}
