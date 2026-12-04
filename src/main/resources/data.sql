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