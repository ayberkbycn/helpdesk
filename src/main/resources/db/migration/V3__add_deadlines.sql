-- HD-12: response and resolution deadline of a ticket (SR-04, FS-2). Empty until the manager sets a priority.
-- Only adds nullable columns, so the previous application version still runs on this schema (rollback).
ALTER TABLE ticket ADD COLUMN response_deadline TIMESTAMP WITH TIME ZONE;
ALTER TABLE ticket ADD COLUMN resolution_deadline TIMESTAMP WITH TIME ZONE;
