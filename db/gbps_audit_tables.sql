CREATE TABLE IF NOT EXISTS gbps_message_log (
    msg_id VARCHAR(100) PRIMARY KEY,
    country_code VARCHAR(10) NOT NULL,
    target_system VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL,
    payload_hash VARCHAR(64) NOT NULL,
    raw_payload JSONB NOT NULL,
    processed_count INTEGER NOT NULL DEFAULT 0,
    error_message VARCHAR(1000),
    received_at TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS gbps_change_log (
    id BIGSERIAL PRIMARY KEY,
    msg_id VARCHAR(100) NOT NULL REFERENCES gbps_message_log(msg_id),
    table_name VARCHAR(100) NOT NULL,
    action_name VARCHAR(20) NOT NULL,
    affected_rows INTEGER NOT NULL,
    logged_at TIMESTAMPTZ NOT NULL
);
