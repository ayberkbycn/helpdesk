-- HD-14: time a ticket was closed, for the dashboard count of tickets closed in the last 7 days (SR-15).
-- Only adds a nullable column, so the previous application version still runs on this schema (rollback).
-- Tickets closed before this version keep an empty value; there is no backfill.
ALTER TABLE ticket ADD COLUMN closed_at TIMESTAMP WITH TIME ZONE;
