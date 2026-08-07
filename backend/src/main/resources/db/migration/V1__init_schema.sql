-- Users table (single table for all roles, differentiated by 'role')
CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    full_name       VARCHAR(150)  NOT NULL,
    email           VARCHAR(150)  NOT NULL UNIQUE,
    password_hash   VARCHAR(255)  NOT NULL,
    role            VARCHAR(20)   NOT NULL CHECK (role IN ('ADMIN', 'TEACHER', 'STUDENT')),
    is_active       BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP     NOT NULL DEFAULT now()
);

-- Classes / Courses (e.g. "Class 10 - Section A", or "BSc CSE - 3rd Semester")
CREATE TABLE classes (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(150)  NOT NULL,
    description     VARCHAR(500),
    created_at      TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP     NOT NULL DEFAULT now()
);

-- Students belong to exactly one class
ALTER TABLE users ADD COLUMN class_id BIGINT REFERENCES classes(id);

-- Subjects (e.g. "Mathematics", "Physics"), each tied to a class
CREATE TABLE subjects (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(150)  NOT NULL,
    class_id        BIGINT        NOT NULL REFERENCES classes(id) ON DELETE CASCADE,
    created_at      TIMESTAMP     NOT NULL DEFAULT now(),
    UNIQUE (name, class_id)
);

-- Teacher <-> Subject assignment (a teacher can teach a subject for a class)
CREATE TABLE teacher_subject_assignments (
    id              BIGSERIAL PRIMARY KEY,
    teacher_id      BIGINT        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    subject_id      BIGINT        NOT NULL REFERENCES subjects(id) ON DELETE CASCADE,
    created_at      TIMESTAMP     NOT NULL DEFAULT now(),
    UNIQUE (teacher_id, subject_id)
);

-- Assignments created by teachers
CREATE TABLE assignments (
    id              BIGSERIAL PRIMARY KEY,
    title           VARCHAR(200)  NOT NULL,
    description     TEXT,
    subject_id      BIGINT        NOT NULL REFERENCES subjects(id) ON DELETE CASCADE,
    class_id        BIGINT        NOT NULL REFERENCES classes(id) ON DELETE CASCADE,
    teacher_id      BIGINT        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    deadline        TIMESTAMP     NOT NULL,
    max_marks       NUMERIC(6,2)  NOT NULL,
    status          VARCHAR(20)   NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED')),
    created_at      TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP     NOT NULL DEFAULT now()
);

CREATE INDEX idx_assignments_class ON assignments(class_id);
CREATE INDEX idx_assignments_teacher ON assignments(teacher_id);

-- Student submissions
CREATE TABLE submissions (
    id              BIGSERIAL PRIMARY KEY,
    assignment_id   BIGINT        NOT NULL REFERENCES assignments(id) ON DELETE CASCADE,
    student_id      BIGINT        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content         TEXT          NOT NULL,
    submitted_at    TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP     NOT NULL DEFAULT now(),
    status          VARCHAR(20)   NOT NULL DEFAULT 'SUBMITTED' CHECK (status IN ('SUBMITTED', 'LATE', 'GRADED', 'RESUBMIT_REQUESTED')),
    marks_obtained  NUMERIC(6,2),
    feedback        TEXT,
    graded_at       TIMESTAMP,
    UNIQUE (assignment_id, student_id)
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_submissions_assignment ON submissions(assignment_id);
CREATE INDEX idx_submissions_student ON submissions(student_id);
