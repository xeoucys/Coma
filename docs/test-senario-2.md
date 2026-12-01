---

# 2순위 테스트 시나리오 (DB 파트)

- 테스트 일자: 2026-12-02
- 테스트 환경: MariaDB 13.0.2, HeidiSQL 12.20.0.7320
- 대상 DB: `coma_db`
- 테스트 방식: 서비스/화면이 미완성이므로 HeidiSQL에서 DAO가 실행하는 SQL을 직접 실행해 DB 레벨 동작을 검증
- 대상 기능: 납부자 검증 → 자동 마감 → 신청 내역 조회 (실시간 수량 갱신은 1순위의 `decreaseRemaining`, `findByEventId`가 그대로 사용되어 별도 시나리오 없음)
- 초기화: `docs/sql/reset.sql`과 같은 내용의 SQL(신청 내역 삭제, `remaining = capacity`, `closed = FALSE`, 마감 시각 복구)을 직접 실행

## 2순위 테스트 데이터 (data.sql)

| 항목 | 내용 |
|---|---|
| 행사 1 | 1순위와 동일 (옵션A 30 / 옵션B 20) |
| 행사 2 | `자동 마감 테스트(품절)`: 옵션 3 `마지막 1개` 정원 1 / 남은 수량 1, 수령일 2026-12-10 |
| 행사 3 | `자동 마감 테스트(시간)`: 마감 시각이 초기화 시점 5분 뒤, 옵션 4 `마감 임박 옵션` 정원 10 |
| 미납 학번 | `2399999` (`member`에 없음) |

## 테스트 결과 요약

| 번호 | 시나리오 | 기대 결과 | 실제 결과 | 통과 |
|---|---|---|---|---|
| P-1 | 신청 내역이 있는 납부자 삭제 방지 (외래키 RESTRICT) | `1451` 오류로 삭제 막힘, 신청 내역 유지 | `SQL 오류 (1451): Cannot delete or update a parent row: a foreign key constraint fails`, 신청 1행 유지 | O |
| V-1 | 납부자 검증 (`exists`) | 학번만: 있음 1 / 없음 0, 학번+이름: 일치 1 / 이름 불일치 0 / 미납 0 | `1, 0, 1, 0, 0` | O |
| V-2 | 명단 일괄 저장 (`insertAll`, INSERT IGNORE) | 새 학번만 추가, 이미 있는 학번은 건너뛰고 이름 유지 | 첫 `INSERT` 영향 받은 행 1(`2312351`만 추가), 두 번째 `INSERT` 영향 받은 행 0, `2312345`의 이름 `홍길동` 유지 | O |
| C-1 | 품절 자동 마감 (`countAvailable`, `markClosed`) | 마지막 1개 차감 후 남은 옵션 0, 첫 마감 처리 1행, 재처리 0행 | 차감 `Changed: 1`, 마감 처리 `Changed: 1`, 재처리 `Changed: 0`, 행사 2 `closed` = 1 (`countAvailable` 쿼리는 오류 없이 실행, 값 캡처 없음) | O |
| C-2 | 시간 자동 마감 (`findExpiredOpenEvents`, `markClosed`) | 마감 전 0행, 마감 시각 이후 행사 3 1행, 마감 처리 후 목록에서 사라짐 | 마감 전 0행, 마감 시각 이후 행사 3 1행, `Changed: 1` 후 조회 0행, 재처리 `Changed: 0` | O |
| A-1 | 내 신청 내역 조회 (`findByStudent`) | 학번+이름 일치 시 옵션 이름과 함께 최신순, 이름 불일치 시 0행 | 일치 시 `옵션A` 1행, 이름 불일치 0행, 신청 추가 후 2행(행사 2가 먼저) | O |

## 시나리오별 상세

### P-1. 신청 내역이 있는 납부자 삭제 방지

`application.student_id → member` 외래키를 `ON DELETE RESTRICT`로 바꾼 뒤, 신청 내역이 남아 있는 납부자를 지울 수 없는지 확인한다. (이전에는 `CASCADE`라서 신청 내역까지 같이 지워졌다.)

```sql
UPDATE event_option SET remaining = remaining - 1 WHERE option_id = 1 AND remaining > 0;
INSERT INTO application (event_id, option_id, student_id, name, phone, pickup_date)
VALUES (1, 1, '2312345', '홍길동', '010-0000-0000', '2026-12-01');

DELETE FROM member WHERE student_id = '2312345';

SELECT * FROM application;
```

- 기대: `DELETE`에서 `1451` 오류, `SELECT` 결과 신청 1행 유지
- 실제: `UPDATE` `Rows matched: 1  Changed: 1`, `INSERT` 영향 받은 행 2(두 문장 합계), `DELETE`는 아래 오류로 막힘, `SELECT` 결과 신청 1행(학번 `2312345`, `홍길동`) 유지

```
SQL 오류 (1451): Cannot delete or update a parent row: a foreign key constraint fails
(`coma_db`.`application`, CONSTRAINT `3` FOREIGN KEY (`student_id`) REFERENCES `member` (`student_id`))
```

![P-1 - 1451 오류](test-images/10-fk-restrict-error.png)

![P-1 - 신청 내역 유지](test-images/10-fk-restrict-application.png)

### V-1. 납부자 검증 (`MemberDao.exists`)

`exists(studentId)`, `exists(studentId, name)`이 실행하는 `COUNT(*)` 쿼리를 한 번에 확인한다.

```sql
SELECT
  (SELECT COUNT(*) FROM member WHERE student_id = '2312345') AS id_ok,
  (SELECT COUNT(*) FROM member WHERE student_id = '2399999') AS id_missing,
  (SELECT COUNT(*) FROM member WHERE student_id = '2312345' AND name = '홍길동') AS both_ok,
  (SELECT COUNT(*) FROM member WHERE student_id = '2312345' AND name = '김철수') AS name_wrong,
  (SELECT COUNT(*) FROM member WHERE student_id = '2399999' AND name = '홍미납') AS both_missing;
```

| 컬럼 | 의미 | 기대 | 실제 |
|---|---|---|---|
| `id_ok` | 명단에 있는 학번 | 1 | 1 |
| `id_missing` | 명단에 없는 학번(미납) | 0 | 0 |
| `both_ok` | 학번과 이름 일치 | 1 | 1 |
| `name_wrong` | 학번은 있으나 이름 불일치 | 0 | 0 |
| `both_missing` | 미납 학번 | 0 | 0 |

![V-1 - 납부자 검증 결과](test-images/11-verify-exists.png)

### V-2. 명단 일괄 저장 (`MemberDao.insertAll`)

```sql
INSERT IGNORE INTO member (student_id, name) VALUES ('2312345', '홍길동'), ('2312351', '한지민');
INSERT IGNORE INTO member (student_id, name) VALUES ('2312345', '다른이름');
SELECT * FROM member;
DELETE FROM member WHERE student_id = '2312351';
```

- 기대: 첫 `INSERT`는 이미 있는 `2312345`를 건너뛰고 `2312351`만 추가(영향 받은 행 1), 두 번째 `INSERT`는 영향 받은 행 0, `SELECT`에서 `2312345`의 이름은 `홍길동` 그대로
- 실제: 첫 `INSERT` 영향 받은 행 1, 두 번째 `INSERT` 영향 받은 행 0, `SELECT` 결과 4행(`2312345 홍길동`, `2312346 김철수`, `2312347 이영희`, `2312351 한지민`)
- 로그의 `경고: 1`은 `INSERT IGNORE`가 무시한 중복 학번(`Duplicate entry '2312345' for key 'PRIMARY'`)이다.
- 마지막 `DELETE`는 테스트 행 정리

![V-2 - INSERT IGNORE 로그](test-images/12-insertignore-log.png)

![V-2 - member 조회](test-images/12-insertignore-member.png)

### C-1. 품절 자동 마감 (행사 2)

마지막 1개가 팔리면 모든 옵션이 품절이 되고, 그때 행사를 마감 처리한다. 이미 마감된 행사는 다시 처리되지 않는다(알림 중복 방지).

```sql
SELECT COUNT(*) FROM event_option WHERE event_id = 2 AND remaining > 0;
UPDATE event_option SET remaining = remaining - 1 WHERE option_id = 3 AND remaining > 0;
SELECT COUNT(*) FROM event_option WHERE event_id = 2 AND remaining > 0;
UPDATE event SET closed = TRUE WHERE event_id = 2 AND closed = FALSE;
UPDATE event SET closed = TRUE WHERE event_id = 2 AND closed = FALSE;
SELECT event_id, closed FROM event WHERE event_id = 2;
```

| 단계 | 기대 | 실제 |
|---|---|---|
| 1. `countAvailable` (차감 전) | 1 | 1 |
| 2. `decreaseRemaining` | `Changed: 1` | `Rows matched: 1  Changed: 1` |
| 3. `countAvailable` (차감 후) | 0 | 0 (캡쳐 누락) |
| 4. `markClosed` (첫 번째) | `Changed: 1` | `Rows matched: 1  Changed: 1` |
| 5. `markClosed` (두 번째) | `Changed: 0` | `Rows matched: 0  Changed: 0` |
| 6. 행사 2의 `closed` | 1 | 1 |

![C-1 - 실행 로그](test-images/13-autoclose-soldout-log.png)

![C-1 - 마감된 행사 2](test-images/13-autoclose-soldout-event.png)

### C-2. 시간 자동 마감 (행사 3)

초기화 시점에 마감 시각이 5분 뒤로 설정된 행사 3을 사용한다. (행사 3의 마감 시각: 2026-12-02 01:36:01)

```sql
-- 초기화 직후 (마감 5분 전)
SELECT event_id, close_at, closed FROM event WHERE closed = FALSE AND close_at <= NOW();

-- 5분이 지난 뒤
SELECT event_id, close_at, closed FROM event WHERE closed = FALSE AND close_at <= NOW();
UPDATE event SET closed = TRUE WHERE event_id = 3 AND closed = FALSE;
SELECT event_id, close_at, closed FROM event WHERE closed = FALSE AND close_at <= NOW();
UPDATE event SET closed = TRUE WHERE event_id = 3 AND closed = FALSE;
```

| 단계 | 기대 | 실제 |
|---|---|---|
| 1. 마감 5분 전 `findExpiredOpenEvents` | 0행 | 0행 |
| 2. 마감 시각 이후 `findExpiredOpenEvents` | 행사 3 1행 | 행사 3 1행 (`closed` = 0) |
| 3. `markClosed(3)` | `Changed: 1` | `Rows matched: 1  Changed: 1` |
| 4. 마감 처리 후 `findExpiredOpenEvents` | 0행 (목록에서 사라짐) | 0행 |
| 5. `markClosed(3)` 다시 | `Changed: 0` | `Rows matched: 0  Changed: 0` |

- 하단 로그에 보이는 `1064` 구문 오류는 쿼리 입력 중 글자가 섞여 실행된 오타 쿼리의 흔적이며, 테스트 결과와 무관하다.

![C-2 - 마감 전 0행](test-images/14-expired-before.png)

![C-2 - 마감 시각 이후 행사 3](test-images/14-expired-after.png)

![C-2 - 마감 처리 로그](test-images/14-expired-closed-log.png)

### A-1. 내 신청 내역 조회 (`ApplicationDao.findByStudent`)

```sql
-- 학번+이름 일치
SELECT a.application_id, a.event_id, o.name AS option_name, a.student_id, a.name, a.pickup_date, a.applied_at
FROM application a
JOIN event_option o ON a.option_id = o.option_id AND a.event_id = o.event_id
WHERE a.student_id = '2312345' AND a.name = '홍길동'
ORDER BY a.applied_at DESC;

-- 이름 불일치
SELECT a.application_id
FROM application a
JOIN event_option o ON a.option_id = o.option_id AND a.event_id = o.event_id
WHERE a.student_id = '2312345' AND a.name = '김철수'
ORDER BY a.applied_at DESC;

-- 최신순 확인: 행사 2에도 신청을 추가한 뒤 첫 번째 조회를 다시 실행
INSERT INTO application (event_id, option_id, student_id, name, phone, pickup_date)
VALUES (2, 3, '2312345', '홍길동', '010-0000-0000', '2026-12-10');
```

| 단계 | 기대 | 실제 |
|---|---|---|
| 1. 학번+이름 일치 | 행사 1 `옵션A` 1행 | `application_id` 1, `옵션A`, 수령일 2026-12-01, 신청 일시 2026-12-02 01:35:50, 1행 |
| 2. 이름 불일치 | 0행 | 0행 |
| 3. 신청 추가 후 재조회 | 2행, 나중에 신청한 행사 2(`마지막 1개`)가 먼저 | 2행, 1번째 `application_id` 2 `마지막 1개`(01:44:31), 2번째 `application_id` 1 `옵션A`(01:35:50) |

![A-1 - 학번+이름 일치](test-images/15-findbystudent-match.png)

![A-1 - 이름 불일치 0행](test-images/15-findbystudent-wrong-name.png)

![A-1 - 최신순 2행](test-images/15-findbystudent-order.png)

## 2순위 증거 캡처 목록

`docs/test-images/` 폴더에 보관.

| 파일 | 내용 |
|---|---|
| `10-fk-restrict-error.png` | P-1 `1451` 오류 |
| `10-fk-restrict-application.png` | P-1 이후 `application` 1행 유지 |
| `11-verify-exists.png` | V-1 납부자 검증 결과 |
| `12-insertignore-log.png` | V-2 `INSERT IGNORE` 하단 로그 |
| `12-insertignore-member.png` | V-2 이후 `member` 조회 |
| `13-autoclose-soldout-log.png` | C-1 하단 로그 |
| `13-autoclose-soldout-event.png` | C-1 행사 2 `closed` |
| `14-expired-before.png` | C-2 마감 전 0행 |
| `14-expired-after.png` | C-2 마감 시각 이후 행사 3 |
| `14-expired-closed-log.png` | C-2 마감 처리 로그 |
| `15-findbystudent-match.png` | A-1 일치 조회 |
| `15-findbystudent-wrong-name.png` | A-1 이름 불일치 |
| `15-findbystudent-order.png` | A-1 최신순 |

## 참고 사항

- 위 값은 모두 HeidiSQL에서 실제 실행한 결과 화면과 하단 로그 기준.
- C-1의 `countAvailable` 쿼리 결과 값(차감 전 1, 차감 후 0)은 캡처를 남기지 않았다.
- 테스트 종료 후 초기화 SQL로 원상복구.