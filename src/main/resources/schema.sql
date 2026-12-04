USE coma_db;

DROP TABLE IF EXISTS application;
DROP TABLE IF EXISTS member;
DROP TABLE IF EXISTS event_option;
DROP TABLE IF EXISTS event_pickup_date;
DROP TABLE IF EXISTS event;
DROP TABLE IF EXISTS admin;

CREATE TABLE admin (
  admin_id      INT NOT NULL AUTO_INCREMENT,
  login_id      VARCHAR(30) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  PRIMARY KEY (admin_id),
  UNIQUE KEY uk_admin_login_id (login_id)
);

-- 행사: 만든 관리자(admin_id)에게 속함
CREATE TABLE event (
  event_id INT NOT NULL AUTO_INCREMENT,
  admin_id INT NOT NULL,
  name     VARCHAR(100) NOT NULL,
  open_at  DATETIME NOT NULL,
  close_at DATETIME NOT NULL,
  closed   BOOLEAN NOT NULL DEFAULT FALSE,
  PRIMARY KEY (event_id),

  UNIQUE KEY uk_event_event_admin (event_id, admin_id),
  FOREIGN KEY (admin_id) REFERENCES admin (admin_id) ON DELETE RESTRICT
);

CREATE TABLE event_pickup_date (
  event_id    INT NOT NULL,
  pickup_date DATE NOT NULL,
  PRIMARY KEY (event_id, pickup_date),
  FOREIGN KEY (event_id) REFERENCES event (event_id) ON DELETE CASCADE
);

CREATE TABLE event_option (
  option_id INT NOT NULL AUTO_INCREMENT,
  event_id  INT NOT NULL,
  name      VARCHAR(64) NOT NULL,
  capacity  INT NOT NULL,
  remaining INT NOT NULL,
  PRIMARY KEY (option_id),
  UNIQUE KEY uk_event_option_option_event (option_id, event_id),
  CHECK (remaining >= 0 AND remaining <= capacity),
  FOREIGN KEY (event_id) REFERENCES event (event_id) ON DELETE CASCADE
);

-- 납부자 명단: 관리자마다 따로 관리 (같은 학번이 여러 관리자 명단에 있을 수 있음)
CREATE TABLE member (
  admin_id   INT NOT NULL,
  student_id CHAR(7) NOT NULL,
  name       VARCHAR(64) NOT NULL,
  PRIMARY KEY (admin_id, student_id),
  FOREIGN KEY (admin_id) REFERENCES admin (admin_id) ON DELETE RESTRICT
);

CREATE TABLE application (
  application_id INT NOT NULL AUTO_INCREMENT,
  event_id       INT NOT NULL,
  admin_id       INT NOT NULL,   -- 행사 주인. (event_id, admin_id) FK로 event와 항상 일치
  option_id      INT NOT NULL,
  student_id     CHAR(7) NOT NULL,
  name           VARCHAR(64) NOT NULL,
  phone          VARCHAR(20) NOT NULL,
  pickup_date    DATE NOT NULL,
  applied_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  paid           BOOLEAN NOT NULL DEFAULT FALSE,
  PRIMARY KEY (application_id),
  UNIQUE KEY uk_application_student_event (student_id, event_id),
  FOREIGN KEY (event_id, admin_id) REFERENCES event (event_id, admin_id) ON DELETE CASCADE,
  FOREIGN KEY (option_id, event_id) REFERENCES event_option (option_id, event_id) ON DELETE CASCADE,
  FOREIGN KEY (admin_id, student_id) REFERENCES member (admin_id, student_id) ON DELETE RESTRICT,
  FOREIGN KEY (event_id, pickup_date) REFERENCES event_pickup_date (event_id, pickup_date) ON DELETE CASCADE
);