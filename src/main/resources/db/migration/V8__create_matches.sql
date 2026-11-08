CREATE TABLE matches (
    id bigserial primary key,
    lost_report_id bigint not null references reports (id) on delete cascade,
    found_report_id bigint not null references reports(id) on delete cascade,
    score int not null,
    created_at timestamp with time zone not null,
    CONSTRAINT uq_matches_pair UNIQUE (lost_report_id, found_report_id)
);

CREATE INDEX idx_matches_lost_report_id  ON matches (lost_report_id);
CREATE INDEX idx_matches_found_report_id ON matches (found_report_id);