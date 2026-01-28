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
├── Database.java       // DataSource через HikariCP
├── ErrorHandler.java   // централизованный обработчик ошибок
├── EventBot.java       // тонкий бот, делегирует UpdateRouter
├── Main.java           // запуск бота
├── MessageHandler.java // обработка текстовых сообщений
├── RequestService.java // сбор заявки и отправка менеджеру
├── RequestEntry.java   // модель заявки
├── RequestStore.java   // in-memory список заявок
├── Tariff.java         // модель тарифа
├── TariffService.java  // список мероприятий и цены
├── UserProfile.java    // профиль пользователя
├── UserProfileStore.java // профиль в PostgreSQL
├── UserState.java      // состояние пользователя
└── UserStateStore.java // хранилище состояний
```

## Запуск

1. Установите переменные окружения (токен и имя бота задаются через переменные окружения, прямо в код их вставлять не нужно):

```bash
export BOT_TOKEN="123456:ABCDEF..."
export BOT_USERNAME="your_bot_name"
export MANAGER_ID="123456789"
export DB_URL="jdbc:postgresql://localhost:5432/telegram_bot"
export DB_USER="telegram_bot"
export DB_PASSWORD="secret"
```

> Где взять значения:
> - **BOT_TOKEN** — у BotFather в Telegram (после команды `/newbot`).
> - **BOT_USERNAME** — юзернейм бота, который вы задали в BotFather (например, `KidsPartyAgencyBot`).
> - **MANAGER_ID** — ваш личный Telegram ID менеджера (его можно узнать через @userinfobot).
> - **DB_URL / DB_USER / DB_PASSWORD** — доступ к PostgreSQL.

2. IDE (IntelliJ IDEA): откройте **Run/Debug Configurations** → **Environment variables** и добавьте `BOT_TOKEN`, `BOT_USERNAME`, `MANAGER_ID`, `DB_URL`, `DB_USER`, `DB_PASSWORD`.

3. Соберите проект и запустите:

```bash
mvn package
java -cp target/telegram-app-1.0-SNAPSHOT.jar com.example.telegram.Main
```

## PostgreSQL

Бот автоматически создаёт таблицу `bot_users` при старте. Если нужно создать вручную:

```sql
CREATE TABLE IF NOT EXISTS bot_users (
  chat_id BIGINT PRIMARY KEY,
  name TEXT NULL,
  phone TEXT NULL,
  created_at TIMESTAMPTZ DEFAULT now(),
  updated_at TIMESTAMPTZ DEFAULT now()
);
```

Пример минимальной подготовки базы:

```sql
CREATE DATABASE telegram_bot;
CREATE USER telegram_bot WITH PASSWORD 'secret';
GRANT ALL PRIVILEGES ON DATABASE telegram_bot TO telegram_bot;
```

Пример `docker-compose` (опционально):

```yaml
version: "3.8"
services:
  db:
    image: postgres:16
    environment:
      POSTGRES_DB: telegram_bot
      POSTGRES_USER: telegram_bot
      POSTGRES_PASSWORD: secret
    ports:
      - "5432:5432"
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
