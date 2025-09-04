# BookSwap Platform (VolumeHub)

## Архитектура
- **Backend (Java, Spring Boot)**: каталог книг, заявки на обмен, отзывы, точки обмена, админ-функции, Swagger
- **Auth-сервис (Go)**: регистрация, логин, JWT, PostgreSQL
- **Frontend (React, Vite, MUI)**: SPA, современный UI, интеграция с backend/auth
- **PostgreSQL**: единая БД для сервисов
- **Docker Compose**: одновременный запуск всех сервисов

## Запуск
1. Клонируйте проект и перейдите в папку 
2. Запустите:
   ```sh
   docker-compose up --build
   ```
3. Доступ:
   - Frontend: [http://localhost:3000](http://localhost:3000)
   - Swagger (backend): [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
   - Auth API: [http://localhost:8081]

## Основные функции
- Просмотр и фильтрация доступных книг
- Добавление своих книг для обмена
- Оставление отзывов
- Заявки на обмен, точки обмена
- Админ-панель для управления заявками
- Регистрация и вход через отдельный auth-сервис

## Тесты
- Unit-тесты backend: запускаются через Maven (`mvn test`)
- Unit-тесты frontend: можно добавить через Jest/RTL
- Интеграционные тесты: через Postman/Newman или e2e-фреймворки
- Запуск unit-тестов в CI (пример для GitLab CI в `.gitlab-ci.yml`)

## Переменные окружения
- `JWT_SECRET` (auth-gateway)
- `AUTH_DB_DSN` (auth-gateway)
- `SPRING_DATASOURCE_*` (backend)

# GO-Java-book-exchange
