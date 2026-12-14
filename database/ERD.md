# SchoolHub – релационна диаграма

Един ред в `lessons` е час, който се повтаря всяка седмица. Връзката му с `teacher_subjects` показва кой учител води часа и по кой предмет.

```mermaid
erDiagram
    classes {
        integer id PK
        text name UK
    }
    students {
        integer id PK
        text first_name
        text last_name
        integer class_id FK
    }
    teachers {
        integer id PK
        text first_name
        text last_name
    }
    subjects {
        integer id PK
        text name UK
    }
    teacher_subjects {
        integer teacher_id PK, FK
        integer subject_id PK, FK
    }
    rooms {
        integer id PK
        text name UK
    }
    lessons {
        integer id PK
        integer class_id FK
        integer teacher_id FK
        integer subject_id FK
        integer room_id FK
        smallint day_of_week
        time start_time
        time end_time
    }

    classes ||..o{ students : "включва"
    teachers ||--o{ teacher_subjects : "преподава"
    subjects ||--o{ teacher_subjects : "има учители"
    classes ||..o{ lessons : "има часове"
    teacher_subjects ||..o{ lessons : "определя учител и предмет"
    rooms ||..o{ lessons : "приема"
```

**Легенда.** `PK` е първичен ключ, `FK` е външен ключ, а `UK` означава уникална стойност. Двете полета с `PK` в `teacher_subjects` образуват един ключ. В `lessons` същата двойка е един съставен външен ключ.

При `||` има точно един запис, а при `o{` може да има нула или повече. Плътната линия показва, че външният ключ участва в първичния ключ на зависимата таблица. При прекъсната линия зависимата таблица има отделен първичен ключ.

[Описание и правила](README.md) · [SQL схема](schema.sql)
