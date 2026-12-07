-- 테스트 신청 내역 변경/추가 시 data.sql / reset.sql 둘 다 수정할 것
USE coma_db;

DELETE FROM application;

-- 삭제 테스트로 지운 행사 4 복구 (이미 있으면 건너뜀)
INSERT IGNORE INTO event (event_id, name, open_at, close_at, closed)
VALUES (4, '삭제 테스트 행사', '2026-11-20 00:00:00', '2026-12-31 23:59:59', FALSE);
INSERT IGNORE INTO event_option (option_id, event_id, name, capacity, remaining)
VALUES (5, 4, '삭제 테스트 옵션', 5, 5);
INSERT IGNORE INTO event_pickup_date (event_id, pickup_date)
VALUES (4, '2026-12-10');

UPDATE event_option SET remaining = capacity;

ALTER TABLE application AUTO_INCREMENT = 1;

-- 3순위 테스트용 신청 내역 다시 넣기 (data.sql과 같은 내용)
INSERT INTO application (application_id, event_id, option_id, student_id, name, phone, pickup_date, applied_at, paid)
VALUES (1, 1, 1, '2312345', '홍길동',    '010-1111-1111', '2026-12-01', '2026-12-01 10:00:00', TRUE),
       (2, 1, 1, '2312346', '김철수',    '010-2222-2222', '2026-12-02', '2026-12-01 10:00:05', FALSE),
       (3, 1, 1, '2312348', '김,쉼표',   '010-3333-3333', '2026-12-01', '2026-12-01 10:00:10', TRUE),
       (4, 1, 1, '2312349', '이"따옴표', '010-4444-4444', '2026-12-02', '2026-12-01 10:00:10', FALSE),
       (5, 4, 5, '2312347', '이영희',    '010-5555-5555', '2026-12-10', '2026-12-01 11:00:00', FALSE);

-- 남은 수량을 신청 건수에 맞추기
UPDATE event_option o
SET remaining = capacity - (SELECT COUNT(*) FROM application a WHERE a.option_id = o.option_id);

UPDATE event SET closed = FALSE;
UPDATE event SET close_at = '2026-12-31 23:59:59' WHERE event_id IN (1, 2, 4);
UPDATE event SET close_at = NOW() + INTERVAL 5 MINUTE WHERE event_id = 3;