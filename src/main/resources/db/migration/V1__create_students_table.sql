CREATE TABLE students
(
    id         UUID PRIMARY KEY,
    name       VARCHAR(150) NOT NULL,
    email      VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT ck_students_name_not_empty
        CHECK (BTRIM(name) <> ''),

    CONSTRAINT ck_students_email_not_empty
        CHECK (BTRIM(email) <> '')
);

CREATE UNIQUE INDEX uk_students_email_lower
    ON students (LOWER(email));
