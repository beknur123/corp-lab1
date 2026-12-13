# Corporate Programming Lab (Spring Boot & Flyway)


---

## 🏗 Архитектура проекта
Проект спроектирован по принципам модульности и разделения ответственности (Separation of Concerns):
* **`domain`** — чистая бизнес-логика приложения, доменные модели, перечисления (enums) и кастомные бизнес-исключения (`DuplicateTicket`). Не зависит от внешних фреймворков и баз данных.
* **`persistence`** — слой доступа к данным (`TicketJdbc`, `TicketEntity`), отвечающий за выполнение прямых SQL-запросов и взаимодействие с СУБД.
* **`config` / Сервисный слой** — бизнес-сервисы (`OrderService`), управляющие транзакциями (`@Transactional`) и бизнес-правилами приложения.

---

## 🛠 Технологический стек
* **Java 17**
* **Spring Boot 3.2.5** (`spring-boot-starter-jdbc`, `spring-boot-starter-test`)
* **PostgreSQL** (Реляционная база данных)
* **Flyway 10.10.0** (`flyway-core`, `flyway-database-postgresql` для управления миграциями)
* **Maven** (Система сборки проекта)

---

## Миграции базы данных (Flyway)
Управление схемой базы данных полностью перенесено с Hibernate (`ddl-auto`) на версионируемые SQL-скрипты Flyway, расположенные в директории:
`src/main/resources/db/migration/`

* **`V1__create_ticket.sql`** — создает таблицу `ticket` со следующей структурой:
  * `id` (UUID, Primary Key)
  * `business_key` (TEXT, NOT NULL, UNIQUE) — уникальный бизнес-ключ заявки.
  * `status` (TEXT, NOT NULL) — статус заявки с ограничением `CHECK` (`OPEN`, `ASSIGNED`, `CLOSED`).
  * `title` (TEXT, NOT NULL) — название или описание заявки.

---

## Конфигурация (`application.yml`)
Основные настройки подключения к базе данных и интеграции с Flyway:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/css
    username: css
    password: css
  jpa:
    hibernate:
      ddl-auto: validate  
    open-in-view: false
    show-sql: true
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: false
    out-of-order: false