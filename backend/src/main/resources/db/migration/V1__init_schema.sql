-- EduPath AI v1 initial schema

CREATE TABLE students (
id              BIGINT       NOT NULL AUTO_INCREMENT,
email           VARCHAR(255) NOT NULL,
password_hash   VARCHAR(255) NOT NULL,
full_name       VARCHAR(150) NOT NULL,
date_of_birth   DATE         NULL,
gender          ENUM('MALE','FEMALE','OTHER','PREFER_NOT_TO_SAY') NULL,
current_class   INT          NOT NULL,
board           VARCHAR(50)  NOT NULL,
state           VARCHAR(100) NOT NULL,
city            VARCHAR(100) NULL,
school_name     VARCHAR(200) NULL,
interests       TEXT         NULL,
enabled         TINYINT(1)   NOT NULL DEFAULT 1,
created_at      DATETIME(6)  NOT NULL,
updated_at      DATETIME(6)  NOT NULL,
PRIMARY KEY (id),
CONSTRAINT uk_students_email UNIQUE (email),
INDEX idx_students_email (email),
INDEX idx_students_state (state),
INDEX idx_students_enabled (enabled)
);

CREATE TABLE questions (
id              BIGINT       NOT NULL AUTO_INCREMENT,
question_text   TEXT         NOT NULL,
question_order  INT          NOT NULL,
question_type   ENUM('SINGLE_CHOICE') NOT NULL,
category        ENUM('INTEREST','APTITUDE','PERSONALITY') NOT NULL,
options_json    TEXT         NOT NULL,
active          TINYINT(1)   NOT NULL DEFAULT 1,
created_at      DATETIME(6)  NOT NULL,
updated_at      DATETIME(6)  NOT NULL,
PRIMARY KEY (id),
INDEX idx_questions_question_order (question_order),
INDEX idx_questions_active (active),
INDEX idx_questions_category (category),
INDEX idx_questions_active_category_order (active, category, question_order)
);

CREATE TABLE quiz_sessions (
id              BIGINT         NOT NULL AUTO_INCREMENT,
student_id      BIGINT         NOT NULL,
status          ENUM('IN_PROGRESS','SUBMITTED','SCORED') NOT NULL,
started_at      DATETIME(6)    NOT NULL,
submitted_at    DATETIME(6)    NULL,
scored_at       DATETIME(6)    NULL,
score_r         DECIMAL(5, 2)  NULL,
score_i         DECIMAL(5, 2)  NULL,
score_a         DECIMAL(5, 2)  NULL,
score_s         DECIMAL(5, 2)  NULL,
score_e         DECIMAL(5, 2)  NULL,
score_c         DECIMAL(5, 2)  NULL,
primary_code    ENUM('R','I','A','S','E','C') NULL,
secondary_code  ENUM('R','I','A','S','E','C') NULL,
created_at      DATETIME(6)    NOT NULL,
updated_at      DATETIME(6)    NOT NULL,
PRIMARY KEY (id),
CONSTRAINT fk_quiz_sessions_student
FOREIGN KEY (student_id) REFERENCES students (id),
INDEX idx_quiz_sessions_student_id (student_id),
INDEX idx_quiz_sessions_status (status),
INDEX idx_quiz_sessions_student_status (student_id, status),
INDEX idx_quiz_sessions_started_at (started_at)
);

CREATE TABLE answers (
id                      BIGINT       NOT NULL AUTO_INCREMENT,
quiz_session_id         BIGINT       NOT NULL,
question_id             BIGINT       NOT NULL,
selected_option_index   INT          NOT NULL,
answered_at             DATETIME(6)  NOT NULL,
created_at              DATETIME(6)  NOT NULL,
updated_at              DATETIME(6)  NOT NULL,
PRIMARY KEY (id),
CONSTRAINT uk_answer_session_question
UNIQUE (quiz_session_id, question_id),
CONSTRAINT fk_answers_quiz_session
FOREIGN KEY (quiz_session_id) REFERENCES quiz_sessions (id),
CONSTRAINT fk_answers_question
FOREIGN KEY (question_id) REFERENCES questions (id),
INDEX idx_answers_quiz_session_id (quiz_session_id),
INDEX idx_answers_question_id (question_id)
);

CREATE TABLE recommendations (
id                    BIGINT         NOT NULL AUTO_INCREMENT,
student_id            BIGINT         NOT NULL,
quiz_session_id       BIGINT         NOT NULL,
recommendation_type   ENUM('STREAM','CAREER') NOT NULL,
title                 VARCHAR(200)   NOT NULL,
code                  VARCHAR(50)    NOT NULL,
rank_order            INT            NOT NULL,
match_score           DECIMAL(5, 2)  NOT NULL,
rationale             TEXT           NOT NULL,
created_at            DATETIME(6)    NOT NULL,
updated_at            DATETIME(6)    NOT NULL,
PRIMARY KEY (id),
CONSTRAINT fk_recommendations_student
FOREIGN KEY (student_id) REFERENCES students (id),
CONSTRAINT fk_recommendations_quiz_session
FOREIGN KEY (quiz_session_id) REFERENCES quiz_sessions (id),
INDEX idx_recommendations_student_id (student_id),
INDEX idx_recommendations_quiz_session_id (quiz_session_id),
INDEX idx_recommendations_session_rank (quiz_session_id, rank_order)
);
