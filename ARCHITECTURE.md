# GBPS Database Sync Reference Design

## Why this design

The payload from GBPS is an integration change-feed, not a stable domain object. It contains:

- the target table
- the action to execute
- the key columns
- the dynamic values

That means the safe solution is not JPA entities or generic string-built SQL from the request body. The right production shape is a transactional ingestion service with explicit table metadata, request validation, idempotency, and audit logging.

## Core decisions

1. Use a table registry

   Every supported table is defined in code with:

   - physical table name
   - allowed columns
   - key columns

   This prevents SQL injection through `tableName`, `keyid`, or unexpected metadata fields.

2. Keep SQL generation behind a dialect boundary

   `SqlDialect` isolates database-specific syntax. The sample implementation uses PostgreSQL upsert behavior for `INSERT`, which makes replay safer.

3. Make message processing idempotent

   `header.msgId` is treated as the idempotency key and stored in `gbps_message_log`. If the same message arrives again, the service returns `DUPLICATE_SKIPPED` instead of mutating the database twice.

4. Process the full message inside one business transaction

   A GBPS payload often represents one logical change set across multiple related tables. The reference service applies the data changes in one transaction so partial writes do not leave the data inconsistent.

5. Keep audit logging separate from the business transaction status

   Message registration and failure marking use separate transactions so operational history survives even when the business transaction rolls back.

## Validation rules that matter in production

- reject unsupported tables
- reject columns that are not whitelisted
- reject payloads whose `keyid` does not match the configured primary key definition
- reject rows missing required key values
- reject upstream error payloads

## Recommended hardening before go-live

1. Move table metadata to configuration only if it is version-controlled and strongly reviewed. Do not make it freely editable at runtime.
2. Add authentication on the endpoint. Prefer mTLS or signed requests if GBPS supports it.
3. Add retry strategy only at the message level, not per SQL statement.
4. Add metrics for processed messages, failed messages, duplicate messages, and per-table row counts.
5. Decide explicitly whether upstream order is authoritative or whether you need a dependency-aware execution planner for parent-child deletes and inserts.
6. Add integration tests against the real target database dialect with representative payloads.

## Files to look at first

- `src/main/java/com/example/gbpssync/service/GbpsIngestionService.java`
- `src/main/java/com/example/gbpssync/service/PayloadValidator.java`
- `src/main/java/com/example/gbpssync/sql/PostgresSqlDialect.java`
- `src/main/java/com/example/gbpssync/config/TableRegistryConfig.java`
