-- Indices supporting the KBA search API (/geocode/kba/search).
--
-- Name searches are case- and accent-insensitive substring matches, so normalized copies of the names are stored and
-- indexed with trigrams.  (unaccent() isn't IMMUTABLE, so it can't be used in an expression index directly.)

CREATE EXTENSION IF NOT EXISTS unaccent;
CREATE EXTENSION IF NOT EXISTS pg_trgm;

ALTER TABLE kba ADD COLUMN IF NOT EXISTS search_intname text;
ALTER TABLE kba ADD COLUMN IF NOT EXISTS search_natname text;
UPDATE kba SET
  search_intname = lower(unaccent(coalesce(intname, ''))),
  search_natname = lower(unaccent(coalesce(natname, '')));

DROP INDEX IF EXISTS kba_search_intname_trgm_idx;
CREATE INDEX kba_search_intname_trgm_idx ON kba USING gin(search_intname gin_trgm_ops);
DROP INDEX IF EXISTS kba_search_natname_trgm_idx;
CREATE INDEX kba_search_natname_trgm_idx ON kba USING gin(search_natname gin_trgm_ops);

-- Lookup by id (/geocode/kba/{id}), which is exposed as a bigint.
DROP INDEX IF EXISTS kba_sitrecid_idx;
CREATE INDEX kba_sitrecid_idx ON kba ((sitrecid::bigint));

ANALYZE kba;
