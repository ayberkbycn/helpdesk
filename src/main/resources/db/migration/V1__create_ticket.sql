-- HD-27: first schema version. Never edit this file after it is merged;
-- every later change goes into a new V2__..., V3__... file (rollback and data compatibility).
CREATE TABLE ticket (
    id               BIGSERIAL PRIMARY KEY,
    version          BIGINT                   NOT NULL,
    status           VARCHAR(20)              NOT NULL,
    priority         VARCHAR(10),
    title            VARCHAR(200)             NOT NULL,
    category         VARCHAR(30)              NOT NULL,
    description      TEXT                     NOT NULL,
    location         VARCHAR(200)             NOT NULL,
    owner_name       VARCHAR(100)             NOT NULL,
    owner_role       VARCHAR(20)              NOT NULL,
    owner_active     BOOLEAN                  NOT NULL,
    assignee_name    VARCHAR(100),
    assignee_role    VARCHAR(20),
    assignee_active  BOOLEAN,
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    resolution_note  TEXT,
    resolved_at      TIMESTAMP WITH TIME ZONE
);
