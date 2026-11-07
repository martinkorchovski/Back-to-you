CREATE TABLE messages (
    id bigserial primary key,
    claim_id bigint not null references claims (id) on delete cascade,
    sender_id bigint not null references users (id),
    content varchar(2000) not null,
    read_at timestamp with time zone,
    created_at timestamp with time zone
);

CREATE INDEX idx_messages_claim_created ON messages (claim_id, created_at);
CREATE INDEX idx_messages_sender_id ON messages (sender_id);