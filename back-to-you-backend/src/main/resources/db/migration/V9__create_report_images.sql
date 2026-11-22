CREATE TABLE report_images (
    id bigserial primary key,
    report_id bigint not null references reports (id) on delete cascade,
    file_name varchar(100) not null unique,
    content_type varchar(50) not null,
    size_bytes bigint not null,
    created_at timestamp with time zone not null
);

CREATE INDEX idx_report_images_report_id ON report_images (report_id);