USE coma_db;

DELETE FROM application;

UPDATE event_option SET remaining = capacity;

ALTER TABLE application AUTO_INCREMENT = 1;

UPDATE event SET closed = FALSE;
UPDATE event SET close_at = '2026-12-31 23:59:59' WHERE event_id IN (1, 2);
UPDATE event SET close_at = NOW() + INTERVAL 5 MINUTE WHERE event_id = 3;