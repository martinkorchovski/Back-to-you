CREATE TABLE complaints(
    id bigserial primary key,
    report_id bigint not null references reports (id) on delete cascade,
    reporter_id bigint not null references users (id),
    reason varchar(30) not null,
    details varchar(1000),
    status varchar(20) not null,
    handled_by bigint references users (id),
    handled_at timestamp with time zone,
    created_at timestamp with time zone not null
);

CREATE INDEX idx_complaints_status ON complaints (status);
CREATE INDEX idx_complaints_report_id ON complaints (report_id);

CREATE UNIQUE INDEX uq_complaints_open_per_user
    ON complaints (report_id, reporter_id) WHERE status = 'OPEN';