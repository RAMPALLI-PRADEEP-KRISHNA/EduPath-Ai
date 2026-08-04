ALTER TABLE questions
ADD COLUMN riasec_code ENUM('R','I','A','S','E','C') NOT NULL DEFAULT 'R';
