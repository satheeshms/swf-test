CREATE TABLE team (
    id                 UUID         PRIMARY KEY,
    name               VARCHAR(100) NOT NULL CONSTRAINT team_name_key UNIQUE,
    slack_id           VARCHAR(50)  NOT NULL,
    distribution_email VARCHAR(320) NOT NULL,
    created_at         TIMESTAMPTZ  NOT NULL,
    updated_at         TIMESTAMPTZ  NOT NULL
);

CREATE TABLE team_member (
    team_id UUID         NOT NULL REFERENCES team (id) ON DELETE CASCADE,
    email   VARCHAR(320) NOT NULL,
    PRIMARY KEY (team_id, email)
);
