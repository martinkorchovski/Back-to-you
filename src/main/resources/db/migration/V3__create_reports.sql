CREATE TABLE reports (
    id bigserial primary key,
    type varchar(10) not null,
    title varchar(150) not null,
    description varchar(200) not null,
    category_id bigint not null references categories(id),
    city varchar(100) not null,
    location varchar(255) not null,
    event_date date not null,
    status varchar(20) not null,
    user_id bigint not null references users(id),
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

CREATE INDEX idx_reports_type ON reports (type);
CREATE INDEX idx_reports_status ON reports (status);
CREATE INDEX idx_reports_category_id ON reports (category_id);
CREATE INDEX idx_reports_user_id ON reports (user_id);
CREATE INDEX idx_reports_event_date ON reports (event_date);