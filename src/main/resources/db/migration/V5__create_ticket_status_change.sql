-- HD-17: status history of a ticket (SR-16, US-14). One row per status change, in order (position).
-- Only adds a new table, so the previous application version still runs on this schema (rollback).
-- Tickets created before this version have no history rows; there is no backfill.
CREATE TABLE ticket_status_change (
    ticket_id   BIGINT                   NOT NULL REFERENCES ticket (id),
    position    INTEGER                  NOT NULL,
    from_status VARCHAR(20),
    to_status   VARCHAR(20)              NOT NULL,
    changed_by  VARCHAR(100)             NOT NULL,
    changed_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    PRIMARY KEY (ticket_id, position)
);
