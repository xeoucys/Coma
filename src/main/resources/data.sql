-- 테스트 신청 내역 변경/추가 시 data.sql / reset.sql 둘 다 수정할 것
USE coma_db;

INSERT INTO event (event_id, name, open_at, close_at, closed)
VALUES (1, '테스트 행사', '2026-11-20 00:00:00', '2026-12-31 23:59:59', FALSE);

INSERT INTO event_option (option_id, event_id, name, capacity, remaining)
VALUES (1, 1, '옵션A', 30, 30),
       (2, 1, '옵션B', 20, 20);

INSERT INTO event_pickup_date (event_id, pickup_date)
VALUES (1, '2026-12-01'),
       (1, '2026-12-02');

INSERT INTO member (student_id, name)
VALUES ('2312345', '홍길동'),
       ('2312346', '김철수'),
       ('2312347', '이영희');

-- [납부자 검증] 2399999는 member에 일부러 넣지 않은 미납 학번 (명단에 없음 → 안내 메시지 확인용)

-- [자동 마감: 품절] 옵션 1개, 남은 수량 1 → 한 명이 신청하면 모든 옵션이 품절
INSERT INTO event (event_id, name, open_at, close_at, closed)
VALUES (2, '자동 마감 테스트(품절)', '2026-11-20 00:00:00', '2026-12-31 23:59:59', FALSE);

INSERT INTO event_option (option_id, event_id, name, capacity, remaining)
VALUES (3, 2, '마지막 1개', 1, 1);

INSERT INTO event_pickup_date (event_id, pickup_date)
VALUES (2, '2026-12-10');

-- [자동 마감: 스케줄러] 마감 시각이 실행 5분 뒤인 행사
INSERT INTO event (event_id, name, open_at, close_at, closed)
VALUES (3, '자동 마감 테스트(시간)', '2026-11-20 00:00:00', NOW() + INTERVAL 5 MINUTE, FALSE);

INSERT INTO event_option (option_id, event_id, name, capacity, remaining)
VALUES (4, 3, '마감 임박 옵션', 10, 10);

INSERT INTO event_pickup_date (event_id, pickup_date)
VALUES (3, '2026-12-10');

-- [관리자] 테스트 관리자 계정 (비밀번호는 SHA-256 해시로 저장)
-- 해시 전 비밀번호: admin / admin1234, admin2 / admin5678
INSERT INTO admin (admin_id, login_id, password_hash)
VALUES (1, 'admin',  'ac9689e2272427085e35b9d3e3e8bed88cb3434828b43b86fc0596cad4c6e270'),
       (2, 'admin2', 'ab460250edf5cf49c700eea578db1fcec74dd34d953485660d4ce0931408cad8');

-- ===== 3순위 테스트 데이터 =====

-- [CSV 확인용] 이름에 쉼표, 큰따옴표가 들어간 납부자
INSERT INTO member (student_id, name)
VALUES ('2312348', '김,쉼표'),
       ('2312349', '이"따옴표');

-- [명단·입금 여부·집계] 행사 1의 신청 내역 4건 (입금 완료 2, 미입금 2)
-- 모두 옵션A → 옵션B는 신청 0건 (countByOption에서 0으로 나오는지 확인)
-- 3, 4번은 신청 시각이 같음 → 신청 번호 순으로 정렬되는지 확인
INSERT INTO application (application_id, event_id, option_id, student_id, name, phone, pickup_date, applied_at, paid)
VALUES (1, 1, 1, '2312345', '홍길동',    '010-1111-1111', '2026-12-01', '2026-12-01 10:00:00', TRUE),
       (2, 1, 1, '2312346', '김철수',    '010-2222-2222', '2026-12-02', '2026-12-01 10:00:05', FALSE),
       (3, 1, 1, '2312348', '김,쉼표',   '010-3333-3333', '2026-12-01', '2026-12-01 10:00:10', TRUE),
       (4, 1, 1, '2312349', '이"따옴표', '010-4444-4444', '2026-12-02', '2026-12-01 10:00:10', FALSE);

-- 신청 4건만큼 옵션A 남은 수량 줄이기
UPDATE event_option SET remaining = remaining - 4 WHERE option_id = 1;

-- [행사 삭제] 진행 중인 행사 + 신청 1건 (삭제하면 옵션, 수령일, 신청 내역이 같이 지워지는지 확인)
INSERT INTO event (event_id, name, open_at, close_at, closed)
VALUES (4, '삭제 테스트 행사', '2026-11-20 00:00:00', '2026-12-31 23:59:59', FALSE);

INSERT INTO event_option (option_id, event_id, name, capacity, remaining)
VALUES (5, 4, '삭제 테스트 옵션', 5, 4);

INSERT INTO event_pickup_date (event_id, pickup_date)
VALUES (4, '2026-12-10');

INSERT INTO application (application_id, event_id, option_id, student_id, name, phone, pickup_date, applied_at, paid)
VALUES (5, 4, 5, '2312347', '이영희', '010-5555-5555', '2026-12-10', '2026-12-01 11:00:00', FALSE);