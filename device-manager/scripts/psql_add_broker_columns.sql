-- SQL helper to add username/password to broker table if missing
ALTER TABLE broker ADD COLUMN IF NOT EXISTS username text;
ALTER TABLE broker ADD COLUMN IF NOT EXISTS password text;

-- verify
SELECT column_name FROM information_schema.columns WHERE table_name='broker' ORDER BY column_name;

