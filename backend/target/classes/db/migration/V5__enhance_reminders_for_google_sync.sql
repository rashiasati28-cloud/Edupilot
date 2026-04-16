ALTER TABLE reminders
    ADD COLUMN IF NOT EXISTS remind_date DATE;

ALTER TABLE reminders
    ADD COLUMN IF NOT EXISTS remind_time TIME;

ALTER TABLE reminders
    ADD COLUMN IF NOT EXISTS google_event_id VARCHAR(255);

ALTER TABLE reminders
    ADD COLUMN IF NOT EXISTS google_sync_enabled BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE reminders
SET remind_date = COALESCE(remind_date, CAST(reminder_time AS DATE)),
    remind_time = COALESCE(remind_time, CAST(reminder_time AS TIME))
WHERE reminder_time IS NOT NULL
  AND (remind_date IS NULL OR remind_time IS NULL);

ALTER TABLE reminders
    ALTER COLUMN remind_date SET NOT NULL;

ALTER TABLE reminders
    ALTER COLUMN remind_time SET NOT NULL;
