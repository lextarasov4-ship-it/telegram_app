package com.example.telegram;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class MessageHandler {
    private static final String MENU_TARIFFS = "Тарифы / Мероприятия";
    private static final String MENU_ORDER = "Сделать заявку";
    private static final String MENU_HELP = "Помощь";
    private static final String MENU_MANAGER = "Связаться с менеджером";

    private final TariffService tariffService;
    private final RequestService requestService;
    private final RequestStore requestStore;
    private final UserStateStore userStateStore;
    private final UserProfileStore userProfileStore;
    private final ErrorHandler errorHandler;

    public MessageHandler(TariffService tariffService,
                          RequestService requestService,
                          RequestStore requestStore,
                          UserStateStore userStateStore,
                          UserProfileStore userProfileStore,
                          ErrorHandler errorHandler) {
        this.tariffService = tariffService;
        this.requestService = requestService;
        this.requestStore = requestStore;
        this.userStateStore = userStateStore;
        this.userProfileStore = userProfileStore;
        this.errorHandler = errorHandler;
    }

    public void handle(AbsSender sender, Message message) {
        try {
            handleInternal(sender, message);
        } catch (Exception exception) {
            errorHandler.handleError(sender, message.getChatId(), exception);
        }
    }

    private void handleInternal(AbsSender sender, Message message) throws TelegramApiException {
        String text = message.getText();
        long chatId = message.getChatId();
        UserState state = userStateStore.get(chatId);

        if ("/start".equals(text)) {
            UserProfile profile = userProfileStore.getOrCreate(chatId);
            String displayName = profile.hasName() ? profile.name() : message.getFrom().getFirstName();
            sendWelcome(sender, chatId, displayName);
            return;
        }

        if ("/cancel".equals(text)) {
            cancelFlow(sender, chatId, state);
            return;
        }

        if ("/back".equals(text)) {
            goBack(sender, chatId, state);
            return;
        }

        if ("/requests".equals(text) && isManager(chatId)) {
            sendRequests(sender, chatId);
            return;
        }

        if ("/stats".equals(text) && isManager(chatId)) {
            sendStats(sender, chatId);
            return;
        }

        if (MENU_TARIFFS.equals(text)) {
            state.setStep(UserState.Step.CHOOSING_TARIFF);
            sendTariffList(sender, chatId);
            return;
        }

        if (MENU_ORDER.equals(text)) {
            state.setStep(UserState.Step.CHOOSING_TARIFF);
            sendTariffList(sender, chatId);
            return;
        }

        if (MENU_HELP.equals(text)) {
            sendText(sender, chatId, "Я помогу подобрать программу и принять заявку. Нажмите кнопку меню или используйте /cancel и /back.");
            sendMainMenu(sender, chatId, "Главное меню:");
            return;
        }

        if (MENU_MANAGER.equals(text)) {
            sendText(sender, chatId, "Менеджер свяжется с вами в ближайшее время. Также можно написать @your_manager.");
            return;
        }

        handleStateInput(sender, chatId, text, state);
    }

    private void handleStateInput(AbsSender sender, long chatId, String text, UserState state) throws TelegramApiException {
        if (state.getStep() == UserState.Step.ENTERING_NAME) {
            state.setCustomerName(text);
            userProfileStore.saveName(chatId, text);
            UserProfile profile = userProfileStore.find(chatId).orElse(new UserProfile(chatId, text, null));
            if (profile.hasPhone()) {
                state.setPhoneNumber(profile.phone());
                state.setStep(UserState.Step.CONFIRMING);
                Tariff tariff = tariffService.findByName(state.getTariffName());
                sendConfirmation(sender, chatId, state, tariff);
            } else {
                state.setStep(UserState.Step.ENTERING_PHONE);
                sendText(sender, chatId, "Введите номер телефона (спрошу один раз и запомню):");
            }
            return;
        }

        if (state.getStep() == UserState.Step.ENTERING_PHONE) {
            state.setPhoneNumber(text);
            userProfileStore.savePhone(chatId, text);
            state.setStep(UserState.Step.CONFIRMING);
            Tariff tariff = tariffService.findByName(state.getTariffName());
            sendConfirmation(sender, chatId, state, tariff);
            return;
        }

        sendMainMenu(sender, chatId, "Выберите действие из меню ниже:");
    }

    private void sendWelcome(AbsSender sender, long chatId, String name) throws TelegramApiException {
        String text = "Привет, " + name + "! Я помогу организовать детский праздник. "
            + "Выберите пункт меню ниже.";
        sendMainMenu(sender, chatId, text);
    }

    private void sendMainMenu(AbsSender sender, long chatId, String text) throws TelegramApiException {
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
        sender.execute(message);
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

    private void sendTariffList(AbsSender sender, long chatId) throws TelegramApiException {
        InlineKeyboardMarkup keyboard = InlineKeyboardMarkup.builder()
            .keyboard(createTariffButtons())
            .build();

        SendMessage message = SendMessage.builder()
            .chatId(String.valueOf(chatId))
            .text("Выберите мероприятие на этот месяц:")
            .replyMarkup(keyboard)
            .build();
        sender.execute(message);
    }

    private List<List<InlineKeyboardButton>> createTariffButtons() {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        for (Map.Entry<String, Tariff> entry : tariffService.getTariffs().entrySet()) {
            InlineKeyboardButton button = InlineKeyboardButton.builder()
                .text(entry.getKey())
                .callbackData(CallbackData.TARIFF.withPayload(entry.getKey()))
                .build();
            rows.add(List.of(button));
        }
        return rows;
    }

    private void sendConfirmation(AbsSender sender, long chatId, UserState state, Tariff tariff) throws TelegramApiException {
        String summary = "Проверьте данные:\n"
            + "Мероприятие: " + state.getTariffName() + "\n"
            + "Имя: " + state.getCustomerName() + "\n"
            + "Телефон: " + state.getPhoneNumber() + "\n"
            + "Стоимость: " + tariff.getPrice() + " ₽\n\n"
            + "Подтверждаем заявку?";

        InlineKeyboardButton confirmButton = InlineKeyboardButton.builder()
            .text("Подтвердить")
            .callbackData(CallbackData.CONFIRM.getCode())
            .build();
        InlineKeyboardButton cancelButton = InlineKeyboardButton.builder()
            .text("Отменить")
            .callbackData(CallbackData.CANCEL.getCode())
            .build();

        InlineKeyboardMarkup keyboard = InlineKeyboardMarkup.builder()
            .keyboard(List.of(List.of(confirmButton, cancelButton)))
            .build();

        SendMessage message = SendMessage.builder()
            .chatId(String.valueOf(chatId))
            .text(summary)
            .replyMarkup(keyboard)
            .build();
        sender.execute(message);
    }

    private void sendText(AbsSender sender, long chatId, String text) throws TelegramApiException {
        SendMessage message = SendMessage.builder()
            .chatId(String.valueOf(chatId))
            .text(text)
            .build();
        sender.execute(message);
    }

    private void cancelFlow(AbsSender sender, long chatId, UserState state) throws TelegramApiException {
        state.setStep(UserState.Step.CANCELLED);
        state.reset();
        sendText(sender, chatId, "Заявка отменена. Если нужно начать заново, выберите мероприятие.");
        sendMainMenu(sender, chatId, "Главное меню:");
    }

    private void goBack(AbsSender sender, long chatId, UserState state) throws TelegramApiException {
        switch (state.getStep()) {
            case CONFIRMING -> {
                state.setStep(UserState.Step.ENTERING_PHONE);
                sendText(sender, chatId, "Вернулись назад. Введите номер телефона:");
            }
            case ENTERING_PHONE -> {
                state.setStep(UserState.Step.ENTERING_NAME);
                sendText(sender, chatId, "Вернулись назад. Введите имя:");
            }
            case ENTERING_NAME -> {
                state.setStep(UserState.Step.CHOOSING_TARIFF);
                sendTariffList(sender, chatId);
            }
            case CHOOSING_TARIFF, IDLE, CANCELLED -> sendMainMenu(sender, chatId, "Главное меню:");
        }
    }

    private void sendRequests(AbsSender sender, long chatId) throws TelegramApiException {
        List<RequestEntry> requests = requestStore.listAll();
        if (requests.isEmpty()) {
            sendText(sender, chatId, "Заявок пока нет.");
            return;
        }
        sendText(sender, chatId, "Список заявок (последние сверху):");
        for (RequestEntry entry : requests) {
            InlineKeyboardButton takeButton = InlineKeyboardButton.builder()
                .text("Взять в работу")
                .callbackData(CallbackData.TAKE_REQUEST.withPayload(String.valueOf(entry.getId())))
                .build();
            InlineKeyboardMarkup keyboard = InlineKeyboardMarkup.builder()
                .keyboard(List.of(List.of(takeButton)))
                .build();
            String text = "Заявка #" + entry.getId() + "\n"
                + "Клиент: " + entry.getCustomerName() + "\n"
                + "Телефон: " + entry.getPhoneNumber() + "\n"
                + "Мероприятие: " + entry.getTariffName() + "\n"
                + "Цена: " + entry.getPrice() + " ₽\n"
                + "Статус: " + entry.getStatus();
            SendMessage message = SendMessage.builder()
                .chatId(String.valueOf(chatId))
                .text(text)
                .replyMarkup(keyboard)
                .build();
            sender.execute(message);
        }
    }

    private void sendStats(AbsSender sender, long chatId) throws TelegramApiException {
        long count = requestStore.count();
        sendText(sender, chatId, "Всего заявок: " + count);
    }

    private boolean isManager(long chatId) {
        return requestService.getManagerId() == chatId;
    }
}
