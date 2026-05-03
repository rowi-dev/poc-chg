package com.example.gbpssync.service;

import com.example.gbpssync.api.GbpsPayload;
import com.example.gbpssync.api.GbpsPayload.GbpsChange;
import com.example.gbpssync.domain.TableDefinition;
import com.example.gbpssync.domain.TableRegistry;
import com.example.gbpssync.sql.SqlDialect;
import com.example.gbpssync.sql.SqlStatement;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class GbpsIngestionService {

    private static final String CURRENT_TIMESTAMP_TOKEN = "CURRENT_TIMESTAMP";

    private final PayloadValidator payloadValidator;
    private final TableRegistry tableRegistry;
    private final SqlDialect sqlDialect;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final AuditRepository auditRepository;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public GbpsIngestionService(
            PayloadValidator payloadValidator,
            TableRegistry tableRegistry,
            SqlDialect sqlDialect,
            NamedParameterJdbcTemplate jdbcTemplate,
            AuditRepository auditRepository,
            PlatformTransactionManager transactionManager,
            Clock clock
    ) {
        this.payloadValidator = payloadValidator;
        this.tableRegistry = tableRegistry;
        this.sqlDialect = sqlDialect;
        this.jdbcTemplate = jdbcTemplate;
        this.auditRepository = auditRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.clock = clock;
    }

    public ProcessingResult process(GbpsPayload payload) {
        payloadValidator.validate(payload);

        boolean accepted = auditRepository.registerMessage(payload);
        if (!accepted) {
            return new ProcessingResult(
                    payload.header().msgId(),
                    "DUPLICATE_SKIPPED",
                    0,
                    OffsetDateTime.now(clock)
            );
        }

        try {
            Integer processedCount = transactionTemplate.execute(status -> executeChanges(payload));
            if (processedCount == null) {
                throw new IllegalStateException("GBPS transaction completed without a result");
            }
            auditRepository.markCompleted(payload.header().msgId(), processedCount);
            return new ProcessingResult(
                    payload.header().msgId(),
                    "COMPLETED",
                    processedCount,
                    OffsetDateTime.now(clock)
            );
        } catch (RuntimeException exception) {
            auditRepository.markFailed(payload.header().msgId(), exception);
            throw exception;
        }
    }

    private int executeChanges(GbpsPayload payload) {
        int processedCount = 0;

        for (GbpsChange change : payload.data()) {
            TableDefinition definition = tableRegistry.getRequired(change.tableName());
            Map<String, Object> normalizedMetaData = normalizeMetaData(change.metaData());
            SqlStatement sqlStatement = switch (change.action()) {
                case INSERT -> sqlDialect.insert(definition, normalizedMetaData);
                case UPDATE -> sqlDialect.update(definition, normalizedMetaData);
                case DELETE -> sqlDialect.delete(definition, normalizedMetaData);
            };

            int affectedRows = jdbcTemplate.update(sqlStatement.sql(), sqlStatement.params());
            auditRepository.logChange(payload.header().msgId(), change.tableName(), change.action(), affectedRows);
            processedCount++;
        }

        return processedCount;
    }

    private Map<String, Object> normalizeMetaData(Map<String, Object> metaData) {
        Map<String, Object> normalized = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : metaData.entrySet()) {
            normalized.put(entry.getKey(), normalizeValue(entry.getValue()));
        }
        return normalized;
    }

    private Object normalizeValue(Object value) {
        if (value instanceof String stringValue && CURRENT_TIMESTAMP_TOKEN.equalsIgnoreCase(stringValue)) {
            return OffsetDateTime.now(clock);
        }
        return value;
    }
}
