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
| ВоТ | Контейнеризация на frontend-а, backend-а и базата данни, мрежи и постоянен обем за данните, разполагане в Kubernetes и автоматично тестване и пускане на всяка нова версия. | Docker, Docker Compose, Kubernetes, GitHub Actions |

## 4. Архитектура

Приложението има три компонента: frontend, backend и база данни. Всеки работи в отделен контейнер.

```mermaid
flowchart LR
    U[Браузър] -->|HTTP| F[Frontend<br/>nginx, HTML, CSS, JavaScript]
    F -->|REST API / JSON| B[Backend<br/>Java, Spring Boot]
    B -->|JDBC / SQL| D[(PostgreSQL)]
    D --- V[(Постоянен обем)]
```

Backend-ът е разделен на слоеве. Всеки слой познава само този под него:

```mermaid
flowchart TD
    C[controller<br/>приема HTTP заявки] --> S[service<br/>проверява правилата]
    S --> R[repository<br/>интерфейси за данните]
    J[repository/jdbc<br/>SQL заявки] -. изпълнява .-> R
    J --> D[(PostgreSQL)]
```

Класовете от `model` (ученик, учител, час) се използват от всички слоеве и не зависят от никой от тях. `service` познава само интерфейсите, затова базата може да се смени, без да се променят правилата.

## 5. Модел на базата данни

Базата има седем таблици и правила за съставяне на седмичното разписание.

[E/R диаграма](database/ERD.md) · [SQL схема](database/schema.sql) · [Таблици, връзки и правила](database/README.md)

| Таблица | Полета |
| --- | --- |
| classes | id, name |
| students | id, first_name, last_name, class_id |
| teachers | id, first_name, last_name |
| subjects | id, name |
| teacher_subjects | teacher_id, subject_id |
| rooms | id, name |
| lessons | id, class_id, teacher_id, subject_id, room_id, day_of_week, start_time, end_time |

Всеки ученик принадлежи към един клас. Двойката `(teacher_id, subject_id)` е съставен първичен ключ в `teacher_subjects` и външен ключ в `lessons`. Така учебен час може да се запише само за учител, който преподава избрания предмет.

PostgreSQL не допуска застъпване на часове в един и същ ден за един клас, учител или кабинет. Два последователни часа могат да имат обща граница. При въвеждане на разписанието Java приложението проверява избора и обяснява на потребителя къде има конфликт.

## 6. Обектно-ориентиран модел

| Принцип | Къде е в кода |
| --- | --- |
| Капсулация | Полетата са `private final`. Класът сам проверява данните си, например `Person` не допуска празно име. |
| Наследяване | `Student` и `Teacher` наследяват `Person`. `SchoolClass`, `Subject` и `Room` наследяват `NamedEntity`. |
| Абстракция | `CrudRepository` казва какво може да се прави с данните, без да казва как. |
| Полиморфизъм | `LessonService` извиква `isBroken()` на всяко правило, без да знае кое точно е то. |

| SOLID | Къде е в кода |
| --- | --- |
| Една отговорност (S) | Controller приема заявката, service проверява правилата, repository работи с базата. |
| Отворен за разширение (O) | Ново правило за конфликт е нов клас. `LessonService` не се променя. |
| Заместване (L) | В тестовете `InMemoryLessonRepository` замества истинското хранилище. |
| Малки интерфейси (I) | Търсенето по клас и учител е само в `LessonRepository`, а не в общия `CrudRepository`. |
| Зависимост от абстракции (D) | Service класовете получават интерфейси през конструктора си. |

### Шаблони за дизайн

**Repository**

- **Проблем:** ако SQL заявките са сред правилата, кодът трудно се чете и не може да се тества без база.
- **Решение:** достъпът до данните е зад интерфейс.
- **Защо е подходящ:** правилата се тестват без PostgreSQL, а базата може да се смени на едно място.
- **Къде:** интерфейсите са в [repository](backend/src/main/java/bg/tues/schoolhub/repository), а SQL заявките в [repository/jdbc](backend/src/main/java/bg/tues/schoolhub/repository/jdbc).

**Strategy**

- **Проблем:** час може да се застъпи по клас, учител или кабинет. С много `if` проверки един метод би растял при всяко ново правило.
- **Решение:** всяко правило е отделен клас с общ интерфейс `LessonConflictRule`.
- **Защо е подходящ:** правилата са независими и могат да се добавят и тестват едно по едно.
- **Къде:** правилата са в [service/conflict](backend/src/main/java/bg/tues/schoolhub/service/conflict), а се използват в [LessonService](backend/src/main/java/bg/tues/schoolhub/service/LessonService.java).

## 7. Структура на хранилището

```text
├── .github/workflows/   # CI/CD: тестове, images и пускане
├── backend/             # Java приложение, тестове и Dockerfile
├── frontend/            # HTML, CSS, JavaScript, nginx и Dockerfile
├── database/            # Схема, примерни данни, заявки и описание
├── k8s/                 # Настройки за Kubernetes
├── docker-compose.yml
└── README.md
```

## 8. Изтегляне и тестове

```sh
git clone https://github.com/TUES-PBL-2026-2027/11-A_Velina_Tsaneva.git
cd 11-A_Velina_Tsaneva
```

Всички команди по-долу се пускат от тази папка.

Нужни са Java 21 и Maven. База данни не е нужна.

```sh
mvn -f backend/pom.xml verify
```

## 9. Стартиране с Docker Compose

Нужен е Docker Desktop.

```sh
cp .env.example .env          # после смени паролата в .env
docker compose up --build -d
```

Приложението е на <http://localhost:3000>. Спира се с `docker compose down`, а данните остават.

От менюто се отварят седмичното разписание и страниците за управление на данните. При час, който се застъпва с друг, приложението показва каква е причината.

## 10. Стартиране в Kubernetes

Нужен е Kubernetes в Docker Desktop, създаден с kind и 2 nodes. Данните на базата се пазят на node `desktop-worker`.

```sh
cp k8s/secret.yaml.example k8s/secret.yaml     # после смени паролата в secret.yaml
docker compose build
kubectl apply -f k8s/namespace.yaml
kubectl create configmap database-scripts -n schoolhub \
  --from-file=01-schema.sql=database/schema.sql \
  --from-file=02-seed.sql=database/seed.sql
kubectl apply -R -f k8s/
kubectl get pods -n schoolhub
```

Приложението е на <http://localhost:8090>. Базата тук е отделна от тази в Docker Compose.

Полезни команди:

```sh
kubectl get pods -n schoolhub                                      # какво работи
kubectl describe deployment backend -n schoolhub                   # подробности и версия
kubectl logs deployment/backend -n schoolhub                       # съобщения от backend-а
kubectl exec deployment/backend -n schoolhub -- printenv DB_HOST   # настройка от ConfigMap
kubectl delete pod database-0 -n schoolhub                         # базата се връща сама с данните си
```

## 11. CI/CD

При всяко качване в `main` GitHub Actions изпълнява [ci-cd.yml](.github/workflows/ci-cd.yml):

```mermaid
flowchart LR
    P[git push] --> T[Build and test] --> I[Publish images] --> K[Deploy to Kubernetes]
```

1. **Build and test** сглобява backend-а и пуска тестовете. Ако някой тест не мине, всичко спира дотук.
2. **Publish images** прави два Docker images и ги качва в GitHub Container Registry. Етикетът им е номерът на къмита, затова всяка версия е различна.
3. **Deploy to Kubernetes** дава на Kubernetes ключ за личните images и пуска новите версии. Старите копия спират чак когато новите са готови.

При pull request се изпълнява само първата стъпка.

Последната стъпка работи на компютъра с Kubernetes чрез GitHub self-hosted runner. Той се добавя от Settings → Actions → Runners и се пуска с `./run.sh` от папката си.

## 12. Данни

Проектът използва само измислени примерни данни, а не реални лични данни на ученици.
