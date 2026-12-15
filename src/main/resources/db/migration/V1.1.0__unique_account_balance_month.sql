-- One balance per account and month. Fails if duplicates exist: merge those rows first.
ALTER TABLE ONLY account_balance
  ADD CONSTRAINT uk_account_balance_month UNIQUE (account_id, year, month);
