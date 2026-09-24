# Settings-Storage

Веб-приложение для хранения настроек приложений. Позволяет пользователям держать описание своих приложений и их настройки (ключ/значение) в одном месте с разграничением по аккаунтам.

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

**Frontend** (`frontend/`)
- React 19
- TypeScript 6
- Vite 8
- Chakra UI v3
- MobX

**Инфраструктура**
- Docker Compose (backend + frontend + PostgreSQL)
- GitLab CI: сборка образов и деплой на VPS только из ветки `master`

## Структура проекта

```
backend/                       — Spring Boot приложение
  src/main/java/com/gik/settingsstorage/
    controller/                — REST-контроллеры (accounts, users, applications, settings)
    service/<domain>/          — сервисы (интерфейс + имплементация *Imp)
    repository/                — Spring Data JPA репозитории
    entity/                    — сущности (Account, User, Application, Setting)
    security/                  — JWT провайдер и фильтр
    aspect/                    — AOP-логирование
  src/main/resources/db/migration/  — миграции Flyway
  src/main/resources/application.properties — конфигурация

frontend/                      — React приложение (Vite)
  src/pages/                   — ApplicationsPage, AdministrationPage
  src/components/              — таблицы, диалоги, меню, формы
  src/stores/                  — MobX-сторы (user, applications, settings, administration)
  src/requests/                — обёртки над fetch
  src/types/                   — TypeScript-типы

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

## Команды разработки

```bash
# Frontend
npm run dev       # dev-сервер на :3000
npm run build     # tsc -b && vite build

# Backend
./mvnw.cmd -DskipTests compile 
./mvnw.cmd -DskipTests package 
```
