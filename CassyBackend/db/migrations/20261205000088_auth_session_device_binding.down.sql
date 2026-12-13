DROP INDEX idx_auth_sessions_device_active;
ALTER TABLE auth_sessions DROP CONSTRAINT fk_auth_sessions_device;
ALTER TABLE auth_sessions DROP COLUMN device_id;
