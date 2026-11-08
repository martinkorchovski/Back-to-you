CREATE TABLE notifications (
    id bigserial primary key,
    user_id bigint not null references users(id) on delete cascade,
    type varchar(30) not null,
    message varchar(500) not null,
    report_id bigint,
    claim_id bigint,
    read_at timestamp with time zone,
    created_at timestamp with time zone not null
);

CREATE INDEX idx_notifications_user_created ON notifications (user_id, created_at DESC);
CREATE INDEX idx_notifications_user_unread  ON notifications (user_id) WHERE read_at IS NULL;