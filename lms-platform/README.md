# LMS Platform (Учебная платформа)

Веб-приложение на базе **Spring Boot**, **Spring Data JPA (Hibernate)** и **PostgreSQL** для управления курсами, студентами, домашними заданиями и тестированием знаний.

## Структура проекта
```text
lms-platform/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/example/lms/
    │   │   ├── LmsApplication.java          # Точка входа
    │   │   ├── config/                      # Инициализация тестовых данных (DataInitializer)
    │   │   ├── dto/                         # DTO для запросов и ответов
    │   │   ├── entity/                      # 17 JPA-сущностей и Enum-классы
    │   │   ├── repository/                  # Spring Data JPA репозитории (вкл. JOIN FETCH)
    │   │   ├── service/                     # Бизнес-логика (@Transactional)
    │   │   └── web/                         # REST-контроллеры и GlobalExceptionHandler
    │   └── resources/
    │       └── application.yml              # Настройки подключения к PostgreSQL
    └── test/
        ├── java/com/example/lms/
        │   └── LmsIntegrationTest.java      # Интеграционные тесты CRUD и Lazy Loading
        └── resources/
            └── application-test.yml         # Конфигурация тестовой БД
```

---

## Запуск приложения

### 1. Подготовка базы данных
Убедитесь, что PostgreSQL запущен, и создайте пустую базу данных:
```sql
CREATE DATABASE lms_db;
```

### 2. Настройка подключения (опционально)
По умолчанию приложение подключается к `jdbc:postgresql://localhost:5432/lms_db` с логином `postgres` и паролем `postgres`. При необходимости переопределите параметры через переменные окружения:
- `DB_URL` — URL базы данных
- `DB_USER` — имя пользователя БД
- `DB_PASSWORD` — пароль пользователя БД

### 3. Сборка и запуск
Выполните в корневой папке проекта:
```bash
mvn spring-boot:run
```
При старте Hibernate автоматически создаст все необходимые таблицы (`ddl-auto: update`), а компонент `DataInitializer` наполнит базу демонстрационными данными (преподаватель, студенты, курс «Основы Hibernate», модули, уроки, задание и тест).

---

## Основные REST-эндпойнты

### Пользователи
- `POST /api/users` — создание пользователя (студента или преподавателя) с профилем
- `GET /api/users/{id}/assignments` — получение списка домашних заданий, доступных студенту
- `GET /api/users/{userId}/submissions` — просмотр отправленных студентом решений и оценок
- `GET /api/users/{userId}/quiz-results` — просмотр результатов тестов студента

### Курсы и запись на обучение
- `POST /api/courses` — создание нового курса (доступно только пользователям с ролью `TEACHER`)
- `GET /api/courses/{id}` — получение информации о курсе вместе со списком модулей
- `PUT /api/courses/{id}` — обновление названия, описания или преподавателя курса
- `DELETE /api/courses/{id}` — каскадное удаление курса со всеми модулями, уроками и записями
- `POST /api/courses/{id}/enroll?userId={userId}` — запись студента на курс
- `DELETE /api/courses/{id}/enroll?userId={userId}` — отписка студента от курса

### Модули и уроки
- `POST /api/courses/{courseId}/modules` — добавление нового модуля в курс
- `POST /api/modules/{moduleId}/lessons` — добавление урока в модуль

### Домашние задания
- `POST /api/lessons/{lessonId}/assignments` — создание домашнего задания к уроку
- `POST /api/assignments/{id}/submit` — отправка решения студентом
- `GET /api/assignments/{id}/submissions` — получение всех решений по заданию (для преподавателя)
- `PATCH /api/submissions/{submissionId}/grade` — выставление оценки и комментария преподавателем

### Тестирование (Quiz)
- `POST /api/modules/{moduleId}/quiz` — создание теста с вопросами и вариантами ответов для модуля
- `POST /api/quizzes/{id}/take` — прохождение теста студентом и автоматический расчёт баллов

---

## Тестирование и особенности Lazy Loading

В проекте намеренно отключён параметр `spring.jpa.open-in-view: false`, а все связи настроены как `FetchType.LAZY`.
- Попытка обратиться к связанным коллекциям (например, `course.getModules()`) за пределами транзакции вызывает `LazyInitializationException`.
- Для безопасной загрузки графа объектов в репозиториях используются запросы с `JOIN FETCH` (например, `CourseRepository.findByIdWithModules`).

Для запуска интеграционных тестов (проверяющих полный цикл CRUD, каскадные операции, защиту от повторной сдачи работ и работу ленивой загрузки) выполните:
```bash
mvn test
```
