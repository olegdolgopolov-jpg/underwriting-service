CREATE TABLE IF NOT EXISTS agents (
  id uuid PRIMARY KEY,
  name text NOT NULL,
  email text NOT NULL,
  phone text NOT NULL,
  status text NOT NULL,
  version BIGINT DEFAULT 0 NOT NULL,
  created_at timestamptz(6) NOT NULL DEFAULT statement_timestamp(),
  updated_at timestamptz(6) NOT NULL DEFAULT statement_timestamp()
);

CREATE UNIQUE INDEX IF NOT EXISTS agents_unique_email_idx ON agents(email);
