\set ON_ERROR_STOP on
SELECT 'CREATE DATABASE onboarding'
WHERE NOT EXISTS (
  SELECT 1 FROM pg_database WHERE datname = 'onboarding'
)\gexec
\connect onboarding
