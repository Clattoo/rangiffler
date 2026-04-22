# Rangiffler

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5-green)
![React](https://img.shields.io/badge/React-TypeScript-61dafb)
![GraphQL](https://img.shields.io/badge/GraphQL-Apollo-E10098)
![gRPC](https://img.shields.io/badge/gRPC-enabled-244c5a)
![Kafka](https://img.shields.io/badge/Kafka-enabled-231f20)
![Docker](https://img.shields.io/badge/Docker-ready-2496ed)
![Allure](https://img.shields.io/badge/Allure-reporting-8A2BE2)

**Rangiffler** - дипломный микросервисный проект о путешествиях и фотографиях.

Платформа позволяет пользователю:
- зарегистрироваться и авторизоваться
- редактировать профиль
- загружать и изменять фотографии
- работать с друзьями и заявками
- просматривать ленту путешествий

---

## Содержание

- [О проекте](#о-проекте)
- [Архитектура](#архитектура)
- [Функциональность](#функциональность)
- [Технологический стек](#технологический-стек)
- [Структура проекта](#структура-проекта)
- [Запуск проекта локально](#запуск-проекта-локально)
- [Запуск проекта в Docker](#запуск-проекта-в-docker)
- [Запуск тестов](#запуск-тестов)
- [Kafka-интеграция](#kafka-интеграция)
- [Что реализовано в рамках диплома](#что-реализовано-в-рамках-диплома)

---

## О проекте

Rangiffler построен в виде набора взаимодействующих сервисов.

Frontend работает через **GraphQL Gateway**, а backend-сервисы обмениваются данными через **gRPC** и **Kafka**.
Проект покрыт UI, GraphQL и gRPC тестами, а для запуска и проверки окружения используются **Docker**, **Selenoid** и **Allure**.

---

## Архитектура

### Backend-сервисы

- **rangiffler-auth** - регистрация, логин, OAuth2 / OpenID Connect
- **rangiffler-gateway** - GraphQL gateway для frontend
- **rangiffler-userdata** - профиль пользователя, друзья, заявки
- **rangiffler-photo** - фотографии, лайки, лента
- **rangiffler-geo** - справочник стран
- **rangiffler-grpc-common** - общие protobuf / gRPC контракты

### Frontend

- **rangiffler-gql-client** - React + TypeScript + Apollo Client

### Тестовый модуль

- **rangiffler-e-2-e-tests** - UI, GraphQL и gRPC тесты

---

## Функциональность

### Пользовательский функционал

- регистрация нового пользователя
- авторизация в системе
- редактирование профиля
- загрузка и редактирование фото
- удаление фото
- работа с друзьями
- отправка, принятие, отклонение и удаление заявок
- просмотр собственных путешествий и путешествий друзей

### Backend-функционал

- OAuth2 authorization server
- GraphQL API для frontend
- gRPC взаимодействие между сервисами
- Kafka-синхронизация пользователей между `auth` и `userdata`
- MySQL + Flyway migrations

### QA / Automation

- UI e2e tests на Selenide
- GraphQL API tests
- gRPC API tests
- Allure reporting
- Selenoid browser execution
- JUnit 5 extensions для подготовки тестовых данных

---

## Технологический стек

### Backend

- Java 21
- Spring Boot
- Spring Security
- Spring Authorization Server
- Spring GraphQL
- Spring Data JPA
- Spring Kafka
- gRPC
- Flyway
- MySQL

### Frontend

- React
- TypeScript
- Vite
- Apollo Client
- GraphQL

### Test / Infra

- JUnit 5
- Selenide
- OkHttp / Retrofit
- Allure
- Docker / Docker Compose
- Selenoid

---

## Структура проекта

```text
rangiffler
├── rangiffler-auth
├── rangiffler-gateway
├── rangiffler-userdata
├── rangiffler-photo
├── rangiffler-geo
├── rangiffler-grpc-common
├── rangiffler-gql-client
├── rangiffler-e-2-e-tests
├── docker-compose-dev.sh
├── docker-compose-tests-local-env.sh
├── docker-compose.yml
└── README.md
```

---

## Запуск проекта локально

### 1. Поднять локальную инфраструктуру

```bash
bash localenv.sh
```

Обычно этим шагом поднимаются необходимые зависимости для локальной разработки, например база данных и сопутствующие сервисы.

### 2. Запустить backend-сервисы

Сервисы можно запускать из IDE или через Gradle.

Примеры запуска:

```bash
cd rangiffler-auth && ./gradlew bootRun
cd rangiffler-gateway && ./gradlew bootRun
cd rangiffler-userdata && ./gradlew bootRun
cd rangiffler-photo && ./gradlew bootRun
cd rangiffler-geo && ./gradlew bootRun
```

### 3. Запустить frontend

```bash
cd rangiffler-gql-client
npm install
npm run dev
```

После этого frontend будет доступен по адресу:

```text
http://localhost:3001
```

---

## Запуск проекта в Docker

### 1. Добавить записи в hosts

Нужно добавить в `/etc/hosts`:

```text
127.0.0.1 auth.rangiffler.dc
127.0.0.1 gateway.rangiffler.dc
127.0.0.1 frontend.rangiffler.dc
```

### 2. При необходимости выполнить Docker login

Если Jib при сборке запрашивает доступ к base image:

```bash
docker login
```

### 3. Запустить проект

```bash
bash docker-compose-dev.sh
```

### 4. Проверить доступность

После старта проект обычно доступен по адресам:

- Frontend: `http://frontend.rangiffler.dc`
- Auth: `http://auth.rangiffler.dc:9000`
- Gateway / GraphiQL: `http://gateway.rangiffler.dc:8080/graphiql`

---

## Запуск тестов

### 1. Поднять проект в Docker

```bash
bash docker-compose-dev.sh
```

### 2. Поднять тестовое окружение

```bash
bash docker-compose-tests-local-env.sh
```

После этого будут доступны:

- Selenoid UI: `http://127.0.0.1:9091/#/`
- Allure UI: `http://127.0.0.1:5252/`

### 3. Запустить тесты

Пример полного запуска e2e-тестов:

```bash
./gradlew :rangiffler-e-2-e-tests:test
```

Пример запуска с удаленным браузером в Selenoid:

```bash
./gradlew :rangiffler-e-2-e-tests:test -Dselenide.remote=http://127.0.0.1:4444/wd/hub
```

Пример запуска конкретного тестового класса:

```bash
./gradlew :rangiffler-e-2-e-tests:test --tests "guru.qa.rangiffler.test.web.MyTravelsTest"
```

---

## Kafka-интеграция

В проекте реализована асинхронная интеграция между сервисами **rangiffler-auth** и **rangiffler-userdata**.

### Сценарий работы

1. Пользователь регистрируется в `rangiffler-auth`
2. `rangiffler-auth` сохраняет пользователя в своей базе данных
3. `rangiffler-auth` публикует событие в Kafka topic `users`
4. `rangiffler-userdata` читает это событие
5. `rangiffler-userdata` создает пользователя в своей базе данных

Такой сценарий позволяет разделить ответственность сервисов и синхронизировать данные пользователя между bounded context-ами.

---

## Что реализовано в рамках диплома

### Backend

- микросервисная архитектура
- OAuth2 / OIDC авторизация
- GraphQL gateway
- gRPC взаимодействие сервисов
- Kafka-интеграция между `auth` и `userdata`
- Flyway migrations
- Dockerized infrastructure

### Frontend

- React SPA
- работа с профилем, людьми, друзьями и фотографиями
- интеграция с GraphQL gateway

### Тестирование

- UI e2e tests
- GraphQL tests
- gRPC tests
- Docker test contour
- Selenoid + Allure

---

## Автор

Дипломный проект по направлению **QA Automation / SDET**.

Если README будет использоваться как финальная GitHub-версия, позже можно дополнительно добавить:
- screenshot ключевых экранов
- ссылку на презентацию диплома
- build badge
- badge с отчетом Allure или CI
