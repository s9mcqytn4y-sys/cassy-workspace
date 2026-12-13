ALTER TABLE auth_sessions ADD COLUMN device_id UUID;

ALTER TABLE auth_sessions ADD CONSTRAINT fk_auth_sessions_device
    FOREIGN KEY (store_id, device_id) REFERENCES devices (store_id, id);

CREATE INDEX idx_auth_sessions_device_active
    ON auth_sessions (store_id, device_id)
    WHERE device_id IS NOT NULL AND revoked_at IS NULL;
