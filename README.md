# SchoolHub – система за дигитализация на училището

## 1. Идея на проекта

SchoolHub е уеб приложение за централизирано съхранение и управление на училищна информация. Целта е учениците, преподавателите, класовете, учебните предмети, кабинетите и седмичното разписание да бъдат организирани в една система. Проектът е вдъхновен от идеята за училищна платформа на Милен Спасов - [Sigma](https://sigma.tues.bg).

## 2. Основни функционалности

- Добавяне, редактиране, изтриване и преглед на ученици, учители, класове, предмети и кабинети.
- Разпределяне на учениците по класове и свързване на учителите с преподаваните от тях предмети.
- Създаване и редактиране на седмично учебно разписание.
- Преглед на разписанието по клас и по учител.
- Търсене и филтриране на информацията.
- Проверка за застъпване на часове за един клас, учител или кабинет.

## 3. Реализация по учебни предмети

| Предмет | Реализация | Технологии |
| --- | --- | --- |
| Бази данни | Релационна база данни, таблици, първични и външни ключове, SQL заявки и връзки между обектите. | PostgreSQL, SQL |
| ООП | Backend на приложението, модели на училищните обекти, бизнес логика, обработка на заявки и връзка с базата данни. | Java, Spring Boot, JDBC |
| РС | Уеб интерфейс за визуализиране, търсене и редактиране на училищната информация чрез заявки към backend-а. | HTML, CSS, JavaScript, REST API |
| ВоТ | Контейнеризация на frontend-а, backend-а и базата данни, настройване на мрежа и постоянен обем за данните и разполагане на приложението върху Linux виртуална машина. | Docker, Docker Compose, Linux, виртуална машина |

## 4. Архитектура

Приложението ще бъде разделено на три основни компонента: frontend, backend и база данни. Frontend-ът изпраща HTTP заявки към Java REST API, което обработва заявките и комуникира с PostgreSQL. Всеки компонент работи в отделен Docker контейнер, като всички контейнери се стартират чрез Docker Compose върху една Linux виртуална машина.

```mermaid
flowchart TD
    U[Потребител - браузър] -->|HTTP| F
    subgraph VM[Linux виртуална машина]
        subgraph Docker[Docker Compose]
            F[Frontend - HTML CSS JavaScript и Nginx]
            B[Backend - Java Spring Boot]
            D[(PostgreSQL)]
            V[(Docker volume)]
            F -->|REST API / JSON| B
            B -->|JDBC / SQL| D
            D --- V
        end
    end
```

## 5. Модел на базата данни

Основни таблици:

| Таблица | Полета |
| --- | --- |
| classes | id, name |
| students | id, first_name, last_name, class_id |
| teachers | id, first_name, last_name |
| subjects | id, name |
| teacher_subjects | teacher_id, subject_id |
| rooms | id, name |
| lessons | id, class_id, teacher_id, subject_id, room_id, day_of_week, start_time, end_time |

```mermaid
erDiagram
    CLASSES ||--o{ STUDENTS : contains
    CLASSES ||--o{ LESSONS : has
    TEACHERS ||--o{ TEACHER_SUBJECTS : teaches
    SUBJECTS ||--o{ TEACHER_SUBJECTS : assigned
    TEACHERS ||--o{ LESSONS : leads
    SUBJECTS ||--o{ LESSONS : covers
    ROOMS ||--o{ LESSONS : hosts
```

В таблицата `teacher_subjects` се използва съставен първичен ключ. Всеки учебен час се свързва с конкретен клас, учител, предмет и кабинет. Backend-ът проверява дали учителят преподава избрания предмет и дали часовете не се застъпват.

## 6. Обектно-ориентиран модел

Основните Java класове ще бъдат `Student`, `Teacher`, `SchoolClass`, `Subject`, `Room` и `Lesson`. Кодът ще бъде разделен на модели, repositories за достъп до базата данни, services за бизнес логиката и controllers за HTTP заявките. Ще се използват капсулация, интерфейси и SOLID принципите.

```mermaid
flowchart LR
    C[LessonController] --> S[LessonService]
    S --> R[LessonRepository - interface]
    I[JdbcLessonRepository] -. implements .-> R
    I --> D[(PostgreSQL)]
    S --> L[Lesson]
```

## 7. Структура на хранилището

```text
schoolhub/
├── backend/          # Java приложение и Dockerfile
├── frontend/         # HTML, CSS, JavaScript и Dockerfile
├── database/         # SQL схема и примерни данни
├── docker-compose.yml
└── README.md
```

## 8. Очакван резултат

Работещо уеб приложение, чрез което може да се управлява основната училищна информация и да се визуализира седмичното разписание. Цялата система ще може да бъде стартирана с `docker compose up --build` на виртуална машина. В учебната версия ще се използват примерни данни, а не реални лични данни на ученици.
