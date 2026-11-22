CREATE TABLE claims (
    id bigserial primary key,
    report_id bigint not null references reports (id) on delete cascade,
    claimant_id bigint not null references users(id),
    message varchar(1000) not null,
    private_proof varchar(1000) not null,
    status varchar(20)not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

CREATE INDEX idx_claims_report_id   ON claims (report_id);
CREATE INDEX idx_claims_claimant_id ON claims (claimant_id);

CREATE UNIQUE INDEX uq_claims_active_per_user
    ON claims (report_id, claimant_id)
    WHERE status IN ('PENDING', 'ACCEPTED');