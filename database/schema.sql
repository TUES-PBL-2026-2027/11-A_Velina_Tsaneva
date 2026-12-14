BEGIN;

CREATE EXTENSION IF NOT EXISTS btree_gist;

-- Интервал в рамките на един ден от седмицата, без конкретна дата.
CREATE TYPE time_range AS RANGE (subtype = time);

CREATE TABLE classes (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name text NOT NULL UNIQUE CHECK (name <> '' AND name = btrim(name))
);

CREATE TABLE students (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name text NOT NULL CHECK (btrim(first_name) <> ''),
    last_name text NOT NULL CHECK (btrim(last_name) <> ''),
    class_id integer NOT NULL REFERENCES classes (id) ON DELETE RESTRICT
);

CREATE TABLE teachers (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name text NOT NULL CHECK (btrim(first_name) <> ''),
    last_name text NOT NULL CHECK (btrim(last_name) <> '')
);

CREATE TABLE subjects (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name text NOT NULL UNIQUE CHECK (name <> '' AND name = btrim(name))
);

CREATE TABLE teacher_subjects (
    teacher_id integer REFERENCES teachers (id) ON DELETE RESTRICT,
    subject_id integer REFERENCES subjects (id) ON DELETE RESTRICT,
    PRIMARY KEY (teacher_id, subject_id)
);

CREATE TABLE rooms (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name text NOT NULL UNIQUE CHECK (name <> '' AND name = btrim(name))
);

CREATE TABLE lessons (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    class_id integer NOT NULL REFERENCES classes (id) ON DELETE RESTRICT,
    teacher_id integer NOT NULL,
    subject_id integer NOT NULL,
    room_id integer NOT NULL REFERENCES rooms (id) ON DELETE RESTRICT,
    day_of_week smallint NOT NULL CHECK (day_of_week BETWEEN 1 AND 5),
    start_time time NOT NULL,
    end_time time NOT NULL,
    FOREIGN KEY (teacher_id, subject_id)
        REFERENCES teacher_subjects (teacher_id, subject_id) ON DELETE RESTRICT,
    CHECK (start_time < end_time),

    -- Краят на един час може да съвпада с началото на следващия.
    CONSTRAINT lessons_class_no_overlap EXCLUDE USING gist (
        class_id WITH =, day_of_week WITH =,
        time_range(start_time, end_time, '[)') WITH &&
    ),
    CONSTRAINT lessons_teacher_no_overlap EXCLUDE USING gist (
        teacher_id WITH =, day_of_week WITH =,
        time_range(start_time, end_time, '[)') WITH &&
    ),
    CONSTRAINT lessons_room_no_overlap EXCLUDE USING gist (
        room_id WITH =, day_of_week WITH =,
        time_range(start_time, end_time, '[)') WITH &&
    )
);

CREATE INDEX students_class_idx ON students (class_id);
CREATE INDEX teacher_subjects_subject_idx ON teacher_subjects (subject_id);
CREATE INDEX lessons_teacher_subject_idx ON lessons (teacher_id, subject_id);

COMMIT;
