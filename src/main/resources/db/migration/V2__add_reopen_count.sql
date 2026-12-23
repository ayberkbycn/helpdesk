-- HD-11: how many times a ticket has been reopened (SR-09). Tickets that already exist start at 0.
ALTER TABLE ticket ADD COLUMN reopen_count INTEGER NOT NULL DEFAULT 0;
