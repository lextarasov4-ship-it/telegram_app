# Telegram bot for kids events (Java 17 + TelegramBots)

Демонстрационный пример Telegram‑бота для агентства детских праздников. Бот:

- показывает главное меню с кнопками (ReplyKeyboardMarkup) сразу после `/start`;
- выводит список мероприятий кнопками (InlineKeyboardMarkup);
- запоминает выбранное мероприятие и состояние диалога;
- задаёт уточняющие вопросы (дата, возраст, гости);
- показывает цену и отправляет заявку менеджеру по `MANAGER_ID`.

## Структура проекта

```
src/main/java/com/example/telegram
├── EventBot.java       // обработка апдейтов, клавиатуры, диалог
├── Main.java           // запуск бота
├── RequestService.java // сбор заявки и отправка менеджеру
├── Tariff.java         // модель тарифа
├── TariffService.java  // список мероприятий и цены
└── UserState.java      // состояние пользователя
```

## Запуск

1. Установите переменные окружения:

```bash
export BOT_TOKEN="123456:ABCDEF..."
export BOT_USERNAME="your_bot_name"
export MANAGER_ID="123456789"
```

2. Соберите проект и запустите:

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
4. Бот задаёт вопросы (дата, возраст ребёнка, гости), показывает стоимость и просит подтверждение.
5. После подтверждения заявка отправляется менеджеру.

## Где смотреть реализацию

- Главное меню (ReplyKeyboardMarkup): `EventBot#sendMainMenu`.
- Список мероприятий (InlineKeyboardMarkup): `EventBot#sendTariffList`.
- Хранилище тарифов в `Map<String, Tariff>`: `TariffService`.
- Состояния пользователей в `ConcurrentHashMap<Long, UserState>`: `EventBot`.
