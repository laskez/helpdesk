CREATE TABLE categories (
                            id BIGSERIAL PRIMARY KEY,
                            name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE tickets (
                         id BIGSERIAL PRIMARY KEY,
                         title VARCHAR(255) NOT NULL,
                         description TEXT,
                         category_id BIGINT NOT NULL REFERENCES categories(id),
                         priority VARCHAR(20) NOT NULL,
                         status VARCHAR(20) NOT NULL,
                         created_at TIMESTAMP WITH TIME ZONE NOT NULL,
                         deadline TIMESTAMP WITH TIME ZONE,
                         closed_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE status_history (
                                id BIGSERIAL PRIMARY KEY,
                                ticket_id BIGINT NOT NULL REFERENCES tickets(id),
                                old_status VARCHAR(20),
                                new_status VARCHAR(20) NOT NULL,
                                changed_at TIMESTAMP WITH TIME ZONE NOT NULL
);

INSERT INTO categories (name) VALUES ('IT'), ('Hardware'), ('Software');