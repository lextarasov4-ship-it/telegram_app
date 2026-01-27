package com.example.telegram;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;

public class EventBot extends TelegramLongPollingBot {
    private final String botUsername;
    private final UpdateRouter updateRouter;

    public EventBot(String token,
                    String botUsername,
                    TariffService tariffService,
                    RequestService requestService,
                    RequestStore requestStore,
                    ErrorHandler errorHandler) {
        super(token);
        this.botUsername = botUsername;
        UserStateStore userStateStore = new UserStateStore();
        this.updateRouter = new UpdateRouter(
            new MessageHandler(tariffService, requestService, requestStore, userStateStore, errorHandler),
            new CallbackHandler(tariffService, requestService, requestStore, userStateStore, errorHandler)
        );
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
