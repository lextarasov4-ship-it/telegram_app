# Telegram bot for kids events (Java 17 + TelegramBots)

Демонстрационный пример Telegram‑бота для агентства детских праздников. Бот:

- показывает главное меню с кнопками (ReplyKeyboardMarkup) сразу после `/start`;
- выводит список мероприятий кнопками (InlineKeyboardMarkup);
- ведёт многошаговый FSM‑диалог (выбор тарифа → имя → телефон → подтверждение);
- запоминает выбранное мероприятие и состояние диалога;
- показывает цену и отправляет заявку менеджеру по `MANAGER_ID`.

## Структура проекта

```
src/main/java/com/example/telegram
├── CallbackData.java   // enum для callback data
├── CallbackHandler.java// обработка inline callbacks
├── ErrorHandler.java   // централизованный обработчик ошибок
├── EventBot.java       // тонкий бот, делегирует UpdateRouter
├── Main.java           // запуск бота
├── MessageHandler.java // обработка текстовых сообщений
├── RequestService.java // сбор заявки и отправка менеджеру
├── RequestEntry.java   // модель заявки
├── RequestStore.java   // in-memory список заявок
├── Tariff.java         // модель тарифа
├── TariffService.java  // список мероприятий и цены
└── UserState.java      // состояние пользователя
└── UserStateStore.java // хранилище состояний
```

## Запуск

1. Установите переменные окружения (токен и имя бота задаются через переменные окружения, прямо в код их вставлять не нужно):

```bash
export BOT_TOKEN="123456:ABCDEF..."
export BOT_USERNAME="your_bot_name"
export MANAGER_ID="123456789"
```

> Где взять значения:
> - **BOT_TOKEN** — у BotFather в Telegram (после команды `/newbot`).
> - **BOT_USERNAME** — юзернейм бота, который вы задали в BotFather (например, `KidsPartyAgencyBot`).
> - **MANAGER_ID** — ваш личный Telegram ID менеджера (его можно узнать через @userinfobot).

2. IDE (IntelliJ IDEA): откройте **Run/Debug Configurations** → **Environment variables** и добавьте `BOT_TOKEN`, `BOT_USERNAME`, `MANAGER_ID`.

3. Соберите проект и запустите:

```bash
mvn package
java -cp target/telegram-app-1.0-SNAPSHOT.jar com.example.telegram.Main
```

## Пример сценария

1. Пользователь нажимает `/start`.
2. Бот отправляет приветствие + главное меню:
   - “Тарифы / Мероприятия”
   - “Сделать заявку”
   - “Помощь”
   - “Связаться с менеджером”
3. Пользователь выбирает “Тарифы / Мероприятия”, бот показывает кнопки:
   - “День рождения”
   - “Квест”
   - “Аниматор”
   - “Фотозона”
   - “Научное шоу”
4. Бот спрашивает имя и телефон, показывает стоимость и просит подтверждение.
5. После подтверждения заявка сохраняется и отправляется менеджеру.

## Команды

- `/start` — приветствие и главное меню.
- `/cancel` — отменить текущую заявку.
- `/back` — вернуться на шаг назад.
- `/requests` — список заявок (только менеджер).
- `/stats` — статистика по заявкам (только менеджер).

## Где смотреть реализацию

- Главное меню (ReplyKeyboardMarkup): `MessageHandler#sendMainMenu`.
- Список мероприятий (InlineKeyboardMarkup): `MessageHandler#sendTariffList`.
- Хранилище тарифов в `Map<String, Tariff>`: `TariffService`.
- Состояния пользователей в `UserStateStore`.
