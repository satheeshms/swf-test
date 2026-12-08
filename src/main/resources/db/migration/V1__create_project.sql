CREATE TABLE project (
    id                 UUID         PRIMARY KEY,
    name               VARCHAR(100) NOT NULL CONSTRAINT project_name_key UNIQUE,
    github_repo        TEXT         NOT NULL CONSTRAINT project_github_repo_key UNIQUE,
    owner_email        TEXT         NOT NULL,
    linear_project_url TEXT         NOT NULL,
    team_name          VARCHAR(100) NOT NULL,
    created_at         TIMESTAMPTZ  NOT NULL,
    updated_at         TIMESTAMPTZ  NOT NULL
);
