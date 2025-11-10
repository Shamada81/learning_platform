# Учебная платформа ORM & Hibernate

Полноценное учебное веб-приложение на базе Spring Boot, демонстрирующее построение сложной доменной модели с использованием JPA/Hibernate, ленивую загрузку связей и ключевые сценарии учебного процесса: управление курсами, заданиями, тестами, записями студентов и отзывами.

## Стек технологий

- Java 17
- Spring Boot 3.4 (Web, Data JPA, Validation, Security)
- PostgreSQL
- Hibernate / JPA
- MapStruct, Lombok
- Flyway (миграции)
- Springdoc OpenAPI (Swagger UI)
- Testcontainers (интеграционные тесты)

## Быстрый старт (режим разработчика)

1. Установите PostgreSQL и создайте базу данных, например `learning_platform`.
2. Склонируйте репозиторий и перейдите в каталог проекта:
   ```bash
   git clone <repo-url>
   cd learning-platform
   ```
3. Настройте переменные окружения (либо `.env`):
   ```bash
   export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/learning_platform
   export SPRING_DATASOURCE_USERNAME=<username>
   export SPRING_DATASOURCE_PASSWORD=<password>
   ```
4. Запустите приложение:
   ```bash
   ./mvnw spring-boot:run
   ```
5. Откройте Swagger UI: http://localhost:8080/swagger-ui/index.html

В профиле `dev` автоматически создаётся набор демо-данных (преподаватель, студент, курс, модуль, урок, задания, квиз и т.д.).

### Запуск в Docker

```bash
docker compose up --build
```

Будут подняты:

- `postgres:16-alpine` с данными в volume `pgdata`;
- контейнер приложения (порт `8080`).

Переменные `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` можно переопределить через окружение.

### Сборка образа вручную

```bash
docker build -t learning-platform .
docker run --rm -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/learning_platform \
  -e SPRING_DATASOURCE_USERNAME=learning \
  -e SPRING_DATASOURCE_PASSWORD=learning \
  learning-platform
```

## Тесты

Интеграционные тесты используют Testcontainers и автоматически поднимут изолированный PostgreSQL:

```bash
./mvnw test
```

GitHub Actions workflow `.github/workflows/ci.yml` выполняет `mvn test` на каждом пуше/PR в `main/master`, используя PostgreSQL 16 как сервис.

## Миграции

Схема БД описана миграцией `src/main/resources/db/migration/V1__init_schema.sql` (Flyway применяется в профиле `dev`, в `test` выключен).

## Основные возможности REST API

* Пользователи и роли (`/api/users`)
* Категории и теги (`/api/categories`, `/api/tags`)
* Управление курсами, модулями, уроками (`/api/courses`, `/api/courses/{id}/modules`, `/api/modules/{id}/lessons`)
* Задания и решения (`/api/lessons/{id}/assignments`, `/api/assignments/{id}/submissions`)
* Запись на курс (`/api/courses/{id}/enrollments`)
* Квизы и прохождение тестов (`/api/quizzes`, `/api/quizzes/{id}/submissions`)
* Отзывы о курсах (`/api/courses/{id}/reviews`)

## Архитектура

* `domain/entity` – JPA-сущности (15+), связи 1:1 / 1:N / M:N, ленивые коллекции.
* `domain/repository` – Spring Data JPA репозитории.
* `service` – бизнес-логика, транзакционный слой, валидация сценариев.
* `web/controller` – REST-контроллеры, DTO, MapStruct-мапперы.
* `config` – безопасность, OpenAPI, Flyway, конфигурации профилей и демо-данные.
* `exception` – единый обработчик ошибок и структуру ответа.

## Как проверить основные сценарии

1. **Запуск** – `./mvnw spring-boot:run` (dev-данные создадутся автоматически).
2. **Курс** – через Swagger: создайте курс, модуль, урок, задание.
3. **Запись студента** – `POST /api/courses/{id}/enrollments`.
4. **Отправка решения** – `POST /api/assignments/{id}/submissions`.
5. **Квиз** – создайте тест, затем отправьте ответы.
6. **Отзывы** – оставьте отзыв после записи на курс.

## Дополнительно

- В профиле `test` используется `ddl-auto=create-drop` и отключён Flyway; в `dev` схема обновляется через миграции.
- Безопасность настроена в режиме `permitAll`, чтобы сосредоточиться на предметной области.
- В папке `src/test/java` – интеграционные сценарии с Testcontainers + сервисные сценарии (Enrollment, Submission, Quiz, Course).
- Добавлены инфраструктурные артефакты: `Dockerfile`, `docker-compose.yml`, GitHub Actions workflow.
- При желании можно расширить проект авторизацией, уведомлениями, аналитикой.


