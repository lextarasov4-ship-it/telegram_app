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
        try {
            if (update.hasMessage() && update.getMessage().hasText()) {
                handleMessage(update.getMessage());
            } else if (update.hasCallbackQuery()) {
                handleCallback(update.getCallbackQuery());
            }
        } catch (TelegramApiException e) {
            throw new RuntimeException("Failed to handle update", e);
        }
    }

    private void handleMessage(Message message) throws TelegramApiException {
        String text = message.getText();
        long chatId = message.getChatId();
        UserState state = userStates.computeIfAbsent(chatId, id -> new UserState());

        if ("/start".equals(text)) {
            sendWelcome(chatId, message.getFrom().getFirstName());
            return;
        }

        if (MENU_TARIFFS.equals(text)) {
            sendTariffList(chatId);
            return;
        }

        if (MENU_ORDER.equals(text)) {
            if (state.getEventName() == null) {
                sendText(chatId, "Для начала выберите мероприятие:");
                sendTariffList(chatId);
            } else {
                askForDate(chatId, state);
            }
            return;
        }

        if (MENU_HELP.equals(text)) {
            sendText(chatId, "Я помогу подобрать программу и принять заявку. Просто выберите мероприятие и ответьте на вопросы.");
            sendMainMenu(chatId, "Главное меню:");
            return;
        }

        if (MENU_MANAGER.equals(text)) {
            sendText(chatId, "Менеджер свяжется с вами в ближайшее время. Также можно написать @your_manager.");
            return;
        }

        handleConversationInput(chatId, message, state);
    }

    private void handleConversationInput(long chatId, Message message, UserState state) throws TelegramApiException {
        String text = message.getText();
        if (state.getStep() == UserState.Step.WAITING_DATE) {
            state.setEventDate(text);
            state.setStep(UserState.Step.WAITING_AGE);
            sendText(chatId, "Супер! Сколько лет ребёнку?");
            return;
        }
        if (state.getStep() == UserState.Step.WAITING_AGE) {
            state.setChildAge(text);
            state.setStep(UserState.Step.WAITING_GUESTS);
            sendText(chatId, "Сколько будет гостей? Укажите примерное количество.");
            return;
        }
        if (state.getStep() == UserState.Step.WAITING_GUESTS) {
            state.setGuestsCount(text);
            state.setStep(UserState.Step.WAITING_CONFIRM);
            Tariff tariff = tariffService.findByName(state.getEventName());
            sendConfirmation(chatId, state, tariff);
            return;
        }

        sendMainMenu(chatId, "Выберите действие из меню ниже:");
    }

    private void handleCallback(CallbackQuery query) throws TelegramApiException {
        String data = query.getData();
        long chatId = query.getMessage().getChatId();
        UserState state = userStates.computeIfAbsent(chatId, id -> new UserState());

        if (data.startsWith(CALLBACK_EVENT_PREFIX)) {
            String eventName = data.substring(CALLBACK_EVENT_PREFIX.length());
            state.setEventName(eventName);
            askForDate(chatId, state);
            answerCallback(query);
            return;
        }

        if (CALLBACK_CONFIRM.equals(data)) {
            Tariff tariff = tariffService.findByName(state.getEventName());
            requestService.sendRequestToManager(this, chatId, query.getFrom().getFirstName(), state, tariff);
            sendText(chatId, "Спасибо! Заявка отправлена менеджеру. Мы скоро свяжемся с вами.");
            state.reset();
            answerCallback(query);
            sendMainMenu(chatId, "Главное меню:");
            return;
        }

        if (CALLBACK_CANCEL.equals(data)) {
            sendText(chatId, "Заявка отменена. Можете выбрать другое мероприятие.");
            state.reset();
            answerCallback(query);
            sendMainMenu(chatId, "Главное меню:");
        }
    }

    private void sendWelcome(long chatId, String name) throws TelegramApiException {
        String text = "Привет, " + name + "! Я помогу организовать детский праздник. "
            + "Выберите пункт меню ниже.";
        sendMainMenu(chatId, text);
    }

    private void sendMainMenu(long chatId, String text) throws TelegramApiException {
        ReplyKeyboardMarkup keyboard = ReplyKeyboardMarkup.builder()
            .keyboard(createMainMenuRows())
            .resizeKeyboard(true)
            .selective(true)
            .build();

        SendMessage message = SendMessage.builder()
            .chatId(String.valueOf(chatId))
            .text(text)
            .replyMarkup(keyboard)
            .build();
        execute(message);
    }

    private List<KeyboardRow> createMainMenuRows() {
        KeyboardRow firstRow = new KeyboardRow();
        firstRow.add(MENU_TARIFFS);
        firstRow.add(MENU_ORDER);

        KeyboardRow secondRow = new KeyboardRow();
        secondRow.add(MENU_HELP);
        secondRow.add(MENU_MANAGER);

        List<KeyboardRow> rows = new ArrayList<>();
        rows.add(firstRow);
        rows.add(secondRow);
        return rows;
    }

    private void sendTariffList(long chatId) throws TelegramApiException {
        InlineKeyboardMarkup keyboard = InlineKeyboardMarkup.builder()
            .keyboard(createTariffButtons())
            .build();

        SendMessage message = SendMessage.builder()
            .chatId(String.valueOf(chatId))
            .text("Выберите мероприятие на этот месяц:")
            .replyMarkup(keyboard)
            .build();
        execute(message);
    }

    private List<List<InlineKeyboardButton>> createTariffButtons() {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        for (Map.Entry<String, Tariff> entry : tariffService.getTariffs().entrySet()) {
            InlineKeyboardButton button = InlineKeyboardButton.builder()
                .text(entry.getKey())
                .callbackData(CALLBACK_EVENT_PREFIX + entry.getKey())
                .build();
            rows.add(List.of(button));
        }
        return rows;
    }

    private void askForDate(long chatId, UserState state) throws TelegramApiException {
        state.setStep(UserState.Step.WAITING_DATE);
        sendText(chatId, "Отличный выбор! На какую дату планируем мероприятие?");
    }

    private void sendConfirmation(long chatId, UserState state, Tariff tariff) throws TelegramApiException {
        String summary = "Проверьте данные:\n"
            + "Мероприятие: " + state.getEventName() + "\n"
            + "Дата: " + state.getEventDate() + "\n"
            + "Возраст ребёнка: " + state.getChildAge() + "\n"
            + "Гостей: " + state.getGuestsCount() + "\n"
            + "Стоимость: " + tariff.getPrice() + " ₽\n\n"
            + "Подтверждаем заявку?";

        InlineKeyboardButton confirmButton = InlineKeyboardButton.builder()
            .text("Подтвердить")
            .callbackData(CALLBACK_CONFIRM)
            .build();
        InlineKeyboardButton cancelButton = InlineKeyboardButton.builder()
            .text("Отменить")
            .callbackData(CALLBACK_CANCEL)
            .build();

        InlineKeyboardMarkup keyboard = InlineKeyboardMarkup.builder()
            .keyboard(List.of(List.of(confirmButton, cancelButton)))
            .build();

        SendMessage message = SendMessage.builder()
            .chatId(String.valueOf(chatId))
            .text(summary)
            .replyMarkup(keyboard)
            .build();
        execute(message);
    }

    private void sendText(long chatId, String text) throws TelegramApiException {
        SendMessage message = SendMessage.builder()
            .chatId(String.valueOf(chatId))
            .text(text)
            .build();
        execute(message);
    }

    private void answerCallback(CallbackQuery query) throws TelegramApiException {
        AnswerCallbackQuery answer = AnswerCallbackQuery.builder()
            .callbackQueryId(query.getId())
            .build();
        execute(answer);
    }
}
