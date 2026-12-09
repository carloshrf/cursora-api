CREATE TABLE enrollments
(
    id          UUID PRIMARY KEY,
    student_id  UUID        NOT NULL,
    course_id   UUID        NOT NULL,
    enrolled_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_enrollments_student
        FOREIGN KEY (student_id)
            REFERENCES students (id),

    CONSTRAINT fk_enrollments_course
        FOREIGN KEY (course_id)
            REFERENCES courses (id),

    CONSTRAINT uk_enrollments_student_course
        UNIQUE (student_id, course_id)
);

CREATE INDEX idx_enrollments_student_id
    ON enrollments (student_id);

CREATE INDEX idx_enrollments_course_id
    ON enrollments (course_id);