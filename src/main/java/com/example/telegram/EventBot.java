package com.example.telegram;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class EventBot extends TelegramLongPollingBot {
    private static final String MENU_TARIFFS = "Тарифы / Мероприятия";
    private static final String MENU_ORDER = "Сделать заявку";
    private static final String MENU_HELP = "Помощь";
    private static final String MENU_MANAGER = "Связаться с менеджером";

    private static final String CALLBACK_EVENT_PREFIX = "EVENT:";
    private static final String CALLBACK_CONFIRM = "CONFIRM";
    private static final String CALLBACK_CANCEL = "CANCEL";

    private final String botUsername;
    private final TariffService tariffService;
    private final RequestService requestService;
    private final Map<Long, UserState> userStates = new ConcurrentHashMap<>();

    public EventBot(String token, String botUsername, TariffService tariffService, RequestService requestService) {
        super(token);
        this.botUsername = botUsername;
        this.tariffService = tariffService;
        this.requestService = requestService;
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
