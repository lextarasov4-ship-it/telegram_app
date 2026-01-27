package com.example.telegram;

import java.util.Optional;

import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardRemove;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class CallbackHandler {
    private final TariffService tariffService;
    private final RequestService requestService;
    private final RequestStore requestStore;
    private final UserStateStore userStateStore;
    private final ErrorHandler errorHandler;

    public CallbackHandler(TariffService tariffService,
                           RequestService requestService,
                           RequestStore requestStore,
                           UserStateStore userStateStore,
                           ErrorHandler errorHandler) {
        this.tariffService = tariffService;
        this.requestService = requestService;
        this.requestStore = requestStore;
        this.userStateStore = userStateStore;
        this.errorHandler = errorHandler;
    }

    public void handle(AbsSender sender, CallbackQuery query) {
        try {
            handleInternal(sender, query);
        } catch (Exception exception) {
            errorHandler.handleError(sender, query.getMessage().getChatId(), exception);
        }
    }

    private void handleInternal(AbsSender sender, CallbackQuery query) throws TelegramApiException {
        long chatId = query.getMessage().getChatId();
        UserState state = userStateStore.get(chatId);

        Optional<CallbackData.ParsedCallback> parsed = CallbackData.parse(query.getData());
        if (parsed.isEmpty()) {
            answerCallback(sender, query);
            return;
        }

        CallbackData.ParsedCallback callback = parsed.get();
        if (callback.type() == CallbackData.TARIFF) {
            String tariffName = callback.payload();
            Tariff tariff = tariffService.findByName(tariffName);
            if (tariff == null) {
                sendText(sender, chatId, "Извините, этот тариф больше недоступен.");
                answerCallback(sender, query);
                return;
            }
            state.setTariffName(tariffName);
            state.setStep(UserState.Step.ENTERING_NAME);
            sendText(sender, chatId, "Как вас зовут? Укажите имя для заявки.");
            answerCallback(sender, query);
            return;
        }

        if (callback.type() == CallbackData.CONFIRM) {
            Tariff tariff = tariffService.findByName(state.getTariffName());
            if (tariff == null) {
                sendText(sender, chatId, "Тариф не найден. Пожалуйста, начните заново.");
                state.reset();
                answerCallback(sender, query);
                return;
            }
            RequestEntry entry = requestStore.create(chatId, state.getCustomerName(), state.getPhoneNumber(), tariff);
            requestService.sendRequestToManager(sender, chatId, query.getFrom().getFirstName(), state, tariff);
            sendText(sender, chatId, "Спасибо! Заявка №" + entry.getId() + " отправлена менеджеру.");
            state.reset();
            answerCallback(sender, query);
            return;
        }

        if (callback.type() == CallbackData.CANCEL) {
            state.reset();
            SendMessage message = SendMessage.builder()
                .chatId(String.valueOf(chatId))
                .text("Заявка отменена. Вы можете начать заново из меню.")
                .replyMarkup(ReplyKeyboardRemove.builder().removeKeyboard(true).build())
                .build();
            sender.execute(message);
            answerCallback(sender, query);
            return;
        }

        if (callback.type() == CallbackData.TAKE_REQUEST && isManager(chatId)) {
            long requestId = Long.parseLong(callback.payload());
            requestStore.findById(requestId).ifPresent(entry -> entry.setStatus(RequestEntry.Status.IN_PROGRESS));
            sendText(sender, chatId, "Заявка #" + requestId + " взята в работу.");
            answerCallback(sender, query);
        }
    }

    private void sendText(AbsSender sender, long chatId, String text) throws TelegramApiException {
        SendMessage message = SendMessage.builder()
            .chatId(String.valueOf(chatId))
            .text(text)
            .build();
        sender.execute(message);
    }

    private void answerCallback(AbsSender sender, CallbackQuery query) throws TelegramApiException {
        AnswerCallbackQuery answer = AnswerCallbackQuery.builder()
            .callbackQueryId(query.getId())
            .build();
        sender.execute(answer);
    }

    private boolean isManager(long chatId) {
        return requestService.getManagerId() == chatId;
    }
}
