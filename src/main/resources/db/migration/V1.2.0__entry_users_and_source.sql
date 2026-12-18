ALTER TABLE entry ADD COLUMN user_id INTEGER;
ALTER TABLE entry ADD COLUMN executed_by INTEGER;
-- which order event created the entry, so a redelivered one creates nothing
ALTER TABLE entry ADD COLUMN source_key CHARACTER VARYING(60);
ALTER TABLE entry ADD CONSTRAINT entry_source_key_unique UNIQUE (source_key);
