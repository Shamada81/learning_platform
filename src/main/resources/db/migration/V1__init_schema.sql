CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version       BIGINT DEFAULT 0 NOT NULL,
    full_name     VARCHAR(128) NOT NULL,
    email         VARCHAR(128) NOT NULL,
    role          VARCHAR(32)  NOT NULL,
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE profiles (
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version       BIGINT DEFAULT 0 NOT NULL,
    user_id       BIGINT NOT NULL,
    bio           VARCHAR(2048),
    avatar_url    VARCHAR(512),
    phone         VARCHAR(32),
    CONSTRAINT fk_profiles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uk_profiles_user UNIQUE (user_id)
);

CREATE TABLE categories (
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version       BIGINT DEFAULT 0 NOT NULL,
    name          VARCHAR(128) NOT NULL,
    CONSTRAINT uk_categories_name UNIQUE (name)
);

CREATE TABLE tags (
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version       BIGINT DEFAULT 0 NOT NULL,
    name          VARCHAR(64) NOT NULL,
    CONSTRAINT uk_tags_name UNIQUE (name)
);

CREATE TABLE courses (
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version       BIGINT DEFAULT 0 NOT NULL,
    title         VARCHAR(256) NOT NULL,
    description   VARCHAR(2048) NOT NULL,
    duration      VARCHAR(64),
    start_date    DATE,
    category_id   BIGINT,
    teacher_id    BIGINT,
    CONSTRAINT fk_courses_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT fk_courses_teacher FOREIGN KEY (teacher_id) REFERENCES users (id),
    CONSTRAINT uk_courses_title_teacher UNIQUE (title, teacher_id)
);

CREATE TABLE course_modules (
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version       BIGINT DEFAULT 0 NOT NULL,
    title         VARCHAR(256) NOT NULL,
    order_index   INTEGER,
    description   VARCHAR(2048),
    course_id     BIGINT NOT NULL,
    CONSTRAINT fk_modules_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE
);

CREATE TABLE lessons (
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version       BIGINT DEFAULT 0 NOT NULL,
    title         VARCHAR(256) NOT NULL,
    content       VARCHAR(4096) NOT NULL,
    video_url     VARCHAR(512),
    module_id     BIGINT NOT NULL,
    CONSTRAINT fk_lessons_module FOREIGN KEY (module_id) REFERENCES course_modules (id) ON DELETE CASCADE
);

CREATE TABLE assignments (
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version       BIGINT DEFAULT 0 NOT NULL,
    title         VARCHAR(256) NOT NULL,
    description   VARCHAR(8192) NOT NULL,
    due_date      TIMESTAMPTZ,
    max_score     INTEGER NOT NULL,
    lesson_id     BIGINT NOT NULL,
    CONSTRAINT fk_assignments_lesson FOREIGN KEY (lesson_id) REFERENCES lessons (id) ON DELETE CASCADE
);

CREATE TABLE enrollments (
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version       BIGINT DEFAULT 0 NOT NULL,
    course_id     BIGINT NOT NULL,
    student_id    BIGINT NOT NULL,
    enrolled_at   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    status        VARCHAR(32) NOT NULL,
    CONSTRAINT fk_enrollments_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT fk_enrollments_student FOREIGN KEY (student_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uk_enrollment_course_student UNIQUE (course_id, student_id)
);

CREATE TABLE course_reviews (
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version       BIGINT DEFAULT 0 NOT NULL,
    course_id     BIGINT NOT NULL,
    student_id    BIGINT NOT NULL,
    rating        INTEGER NOT NULL,
    comment       VARCHAR(4096),
    CONSTRAINT fk_reviews_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_student FOREIGN KEY (student_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uk_course_review_course_student UNIQUE (course_id, student_id)
);

CREATE TABLE quizzes (
    id               BIGSERIAL PRIMARY KEY,
    created_at       TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at       TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version          BIGINT DEFAULT 0 NOT NULL,
    title            VARCHAR(256) NOT NULL,
    time_limit_minutes INTEGER,
    course_id        BIGINT NOT NULL,
    module_id        BIGINT,
    CONSTRAINT fk_quizzes_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT fk_quizzes_module FOREIGN KEY (module_id) REFERENCES course_modules (id) ON DELETE SET NULL
);

CREATE TABLE questions (
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version       BIGINT DEFAULT 0 NOT NULL,
    text          VARCHAR(2048) NOT NULL,
    type          VARCHAR(32) NOT NULL,
    order_index   INTEGER,
    quiz_id       BIGINT NOT NULL,
    CONSTRAINT fk_questions_quiz FOREIGN KEY (quiz_id) REFERENCES quizzes (id) ON DELETE CASCADE
);

CREATE TABLE answer_options (
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version       BIGINT DEFAULT 0 NOT NULL,
    text          VARCHAR(1024) NOT NULL,
    correct       BOOLEAN NOT NULL,
    question_id   BIGINT NOT NULL,
    CONSTRAINT fk_options_question FOREIGN KEY (question_id) REFERENCES questions (id) ON DELETE CASCADE
);

CREATE TABLE quiz_submissions (
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version       BIGINT DEFAULT 0 NOT NULL,
    quiz_id       BIGINT NOT NULL,
    student_id    BIGINT NOT NULL,
    score         INTEGER NOT NULL,
    taken_at      TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    percentage    DOUBLE PRECISION,
    passed        BOOLEAN,
    CONSTRAINT fk_quiz_submission_quiz FOREIGN KEY (quiz_id) REFERENCES quizzes (id) ON DELETE CASCADE,
    CONSTRAINT fk_quiz_submission_student FOREIGN KEY (student_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uk_quiz_submission_quiz_student UNIQUE (quiz_id, student_id)
);

CREATE TABLE submissions (
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version       BIGINT DEFAULT 0 NOT NULL,
    assignment_id BIGINT NOT NULL,
    student_id    BIGINT NOT NULL,
    submitted_at  TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL,
    content       VARCHAR(8192) NOT NULL,
    score         INTEGER,
    feedback      VARCHAR(2048),
    status        VARCHAR(32) NOT NULL,
    CONSTRAINT fk_submissions_assignment FOREIGN KEY (assignment_id) REFERENCES assignments (id) ON DELETE CASCADE,
    CONSTRAINT fk_submissions_student FOREIGN KEY (student_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uk_submission_assignment_student UNIQUE (assignment_id, student_id)
);

CREATE TABLE course_tags (
    course_id BIGINT NOT NULL,
    tag_id    BIGINT NOT NULL,
    CONSTRAINT fk_course_tags_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT fk_course_tags_tag FOREIGN KEY (tag_id) REFERENCES tags (id) ON DELETE CASCADE,
    CONSTRAINT pk_course_tags PRIMARY KEY (course_id, tag_id)
);

CREATE INDEX idx_modules_course ON course_modules(course_id);
CREATE INDEX idx_lessons_module ON lessons(module_id);
CREATE INDEX idx_assignments_lesson ON assignments(lesson_id);
CREATE INDEX idx_enrollments_course ON enrollments(course_id);
CREATE INDEX idx_enrollments_student ON enrollments(student_id);
CREATE INDEX idx_submissions_assignment ON submissions(assignment_id);
CREATE INDEX idx_submissions_student ON submissions(student_id);
CREATE INDEX idx_quiz_submission_quiz ON quiz_submissions(quiz_id);
CREATE INDEX idx_quiz_submission_student ON quiz_submissions(student_id);


