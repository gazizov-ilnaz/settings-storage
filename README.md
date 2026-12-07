# Settings-Storage

Веб-приложение для хранения настроек приложений. Позволяет пользователям держать описание своих приложений и их настройки (ключ/значение) в одном месте с разграничением по аккаунтам.

![Settings-Storage](img.png)

## Возможности

- Регистрация и вход по логину/паролю
- Управление своими приложениями (создание, просмотр, редактирование, удаление)
- Управление настройками выбранного приложения (имя + значение)
- Доступ только к своим данным через привязку записей к аккаунту
- Вкладка «Administration» со списком пользователей (удаление доступно только роли `ADMIN`)

## Технологии

**Backend** (`backend/`)
- Java 17, Spring Boot 4.1.0
- Spring Security + JWT (`jjwt` 0.12)
- Spring Data JPA / Hibernate 7.3
- Flyway (миграции БД), PostgreSQL
- Lombok
- JUnit + Mockito + AssertJ + H2

**Frontend** (`frontend/`)
- React 19
- TypeScript 6
- Vite 8
- Chakra UI v3
- MobX
- Vitest + Testing Library

**Инфраструктура**
- Docker Compose (backend + frontend + PostgreSQL)
- GitLab CI: сборка образов и деплой на VPS только из ветки `master`

## Быстрый старт

### Требования

- **JDK 17+** — backend (`java -version`).
- **Node.js `^20.19.0 || >=22.12.0`** и npm — frontend (Vite 8).
- **Docker Desktop** — PostgreSQL 17 из `docker-compose.yml` (host-порт `5430`).
- Windows: Maven wrapper `backend\mvnw.cmd`; Linux/macOS: `backend/mvnw`.

### 1. Переменные окружения

```bash
cp .env_example .env
```

PowerShell:

```powershell
Copy-Item .env_example .env
```

Заполните `.env`:

| Переменная | Пример | Комментарий |
|---|---|---|
| `JWT_SECRET` | `openssl rand -base64 32` | base64, ≥32 байта после декодирования |
| `POSTGRES_DB` | `settings_storage` | имя БД |
| `POSTGRES_USER` | `settings_storage` | пользователь БД |
| `POSTGRES_PASSWORD` | `change-me` | пароль БД |
| `POSTGRES_DATASOURCE_URL` | `jdbc:postgresql://postgres:5432/settings_storage` | для backend в Docker; локально — `localhost:5430` |

Сгенерировать `JWT_SECRET`:

```bash
openssl rand -base64 32
```

PowerShell:

```powershell
$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

`.env` автоматически читает Docker Compose. Spring Boot сам `.env` не читает —
для локального запуска экспортируйте переменные в оболочку или IDE.

### 2. Весь стек в Docker (самый простой путь)

```bash
docker compose up --build -d
# Frontend: http://localhost
# Backend:  http://localhost:8080
```

Остановка:

```bash
docker compose down       # данные БД сохраняются
docker compose down -v    # удалить и том с БД
```

### 3. Локальный запуск

#### PostgreSQL

```bash
docker compose up -d postgres
```

#### Backend

PowerShell:

```powershell
cd backend
$env:JWT_SECRET="<base64-32-bytes>"
$env:POSTGRES_DATASOURCE_URL="jdbc:postgresql://localhost:5430/settings_storage"
$env:POSTGRES_USER="settings_storage"
$env:POSTGRES_PASSWORD="change-me"
.\mvnw.cmd spring-boot:run
```

bash:

```bash
cd backend
export JWT_SECRET="<base64-32-bytes>"
export POSTGRES_DATASOURCE_URL="jdbc:postgresql://localhost:5430/settings_storage"
export POSTGRES_USER="settings_storage"
export POSTGRES_PASSWORD="change-me"
./mvnw spring-boot:run
```

Flyway применит миграции `V1`–`V5` при старте. Backend: `http://localhost:8080`.

#### Frontend

```bash
cd frontend
npm ci
npm run dev
```

Frontend: `http://localhost:3000`; запросы `/api` проксируются на `http://localhost:8080`.

## Структура проекта

```
backend/                       — Spring Boot приложение
  src/main/java/com/gik/settingsstorage/
    controller/                — REST-контроллеры (accounts, users, applications, settings)
      dto/                     — DTO запросов/ответов с валидацией
    service/<domain>/          — сервисы (интерфейс + имплементация *Imp)
    repository/                — Spring Data JPA репозитории
    entity/                    — сущности (Account, User, Application, Setting)
    enums/                     — UserRole (USER/ADMIN)
    exception/                 — исключения и обработчик ошибок
    security/                  — JWT провайдер и фильтр
    config/                    — SecurityConfig, PasswordEncoder
    aspect/                    — AOP-логирование
  src/main/resources/db/migration/           — миграции Flyway (V1–V5)
  src/main/resources/application.properties  — конфигурация
  src/test/
    java/com/gik/settingsstorage/            — unit-, controller-, repository- и integration-тесты
    resources/application-test.properties    — H2-конфигурация тестов

frontend/                      — React приложение (Vite)
  src/pages/                   — ApplicationsPage, AdministrationPage
  src/components/              — таблицы, диалоги, меню, формы
  src/stores/                  — MobX-сторы (user, applications, settings, administration)
  src/requests/                — обёртки над fetch
  src/hooks/                   — useZoomShortcuts
  src/chakraUI/                — Provider, ColorMode, Toaster, Tooltip
  src/types/                   — TypeScript-типы
  src/test/                    — setup, fixtures, renderWithStore
  src/**/*.test.{ts,tsx}       — тесты рядом с компонентами (Vitest + Testing Library)

docker-compose.yml             — весь стек одной командой
.gitlab-ci.yml                 — CI/CD
```

## Модель данных

- `accounts` — учётные записи (`email`, `login`, `password` — хэш, `role` — `USER`/`ADMIN`, `active`). 1:1 с `users`.
- `users` — профиль пользователя (`first_name`, `last_name`). PK = `account_id`. 1:N с `applications`.
- `applications` — приложения пользователя (`name`, `active`). 1:N с `settings`.
- `settings` — настройки приложения (`name`, `value`, `active`).

**Soft delete:** удаление аккаунтов, приложений и настроек не удаляет ряды — выставляется `active = false`. Записи исчезают из списков и недоступны по id, но сохраняются в БД (обратимо через `UPDATE ... SET active = true`).

## API (префикс `/api`)

| Метод | Путь | Описание |
|-------|------|----------|
| POST | `/accounts/register` | Регистрация, возвращает JWT-токен |
| POST | `/accounts/login` | Вход, возвращает JWT-токен |
| PUT | `/accounts` | Обновление аккаунта |
| DELETE | `/accounts` | Деактивация текущего аккаунта (soft delete) |
| GET | `/users/me` | Текущий пользователь |
| GET | `/users` | Список пользователей |
| GET | `/users/{id}` | Пользователь по id |
| GET | `/users/find?name=` | Поиск по имени |
| PUT | `/users` | Обновление профиля |
| DELETE | `/users/{id}` | Деактивация пользователя (только `ADMIN`, soft delete) |
| GET | `/applications` | Приложения текущего пользователя |
| GET | `/applications/{id}` | Приложение по id |
| POST/PUT/DELETE | `/applications` (+`/{id}`) | CRUD приложений (DELETE — soft delete) |
| GET | `/settings/all/{applicationId}` | Настройки приложения |
| GET | `/settings/{id}` | Настройка по id |
| POST/PUT/DELETE | `/settings` (+`/{id}`) | CRUD настроек (DELETE — soft delete) |

Все эндпоинты, кроме `register` и `login`, требуют заголовок `Authorization: Bearer <token>`.

## CI/CD

`.gitlab-ci.yml`: при пуше в `master` собираются Docker-образы `backend` и `frontend`, публикуются в GitLab Registry и деплоятся на VPS (`docker compose up` в каталоге `/var/www/my-project`).

## Сборка и тесты

### Backend

```powershell
cd backend
.\mvnw.cmd test                        # 178 тестов
.\mvnw.cmd clean package -DskipTests   # → target/SettingsStorage-1.0.jar
java -jar target/SettingsStorage-1.0.jar   # с теми же env-переменными
```

Linux/macOS: замените `.\mvnw.cmd` на `./mvnw`.

### Frontend

```bash
cd frontend
npm ci
npm run test:run        # 129 тестов
npm run test:coverage   # покрытие requests/stores/hooks
npm run lint    
npm run build           
```

### Docker

```bash
docker compose build       # пересобрать образы
docker compose up -d       # запустить
docker compose down        # остановить
docker compose down -v     # остановить и удалить БД
```
