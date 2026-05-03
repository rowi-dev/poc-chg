package com.example.gbpssync.service;

import com.example.gbpssync.api.GbpsPayload;
import com.example.gbpssync.api.GbpsPayload.GbpsChange;
import com.example.gbpssync.domain.TableDefinition;
import com.example.gbpssync.domain.TableRegistry;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class PayloadValidator {

    private final TableRegistry tableRegistry;

    public PayloadValidator(TableRegistry tableRegistry) {
        this.tableRegistry = tableRegistry;
    }

    public void validate(GbpsPayload payload) {
        if (payload.error() != null && isErrorFlagSet(payload.error().hasError())) {
            throw new PayloadValidationException("GBPS sent an error payload. Rejecting database sync.");
        }

        for (GbpsChange change : payload.data()) {
            TableDefinition definition = tableRegistry.getRequired(change.tableName());
            validateKeys(change, definition);
            validateColumns(change, definition);
        }
    }

    private void validateKeys(GbpsChange change, TableDefinition definition) {
        Set<String> payloadKeys = Arrays.stream(change.keyid().split(","))
                .map(String::trim)
                .map(key -> key.toUpperCase(Locale.ROOT))
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));

        Set<String> expectedKeys = new LinkedHashSet<>(definition.keyColumns());
        if (!payloadKeys.equals(expectedKeys)) {
            throw new PayloadValidationException("Key mismatch for table " + definition.tableName()
                    + ". Expected " + expectedKeys + " but received " + payloadKeys);
        }

        for (String keyColumn : definition.keyColumns()) {
            if (!change.metaData().containsKey(keyColumn)) {
                throw new PayloadValidationException("Missing key column " + keyColumn + " for table " + definition.tableName());
            }
            Object value = change.metaData().get(keyColumn);
            if (value == null || value instanceof String stringValue && stringValue.isBlank()) {
                throw new PayloadValidationException("Key column " + keyColumn + " must be non-null for table " + definition.tableName());
            }
        }
    }

    private void validateColumns(GbpsChange change, TableDefinition definition) {
        for (String column : change.metaData().keySet()) {
            if (!definition.allowedColumns().contains(column)) {
                throw new PayloadValidationException("Column " + column + " is not whitelisted for table " + definition.tableName());
            }
        }
    }

    private boolean isErrorFlagSet(Object hasError) {
        if (hasError instanceof Boolean booleanValue) {
            return booleanValue;
        }
        if (hasError instanceof String stringValue) {
            return "true".equalsIgnoreCase(stringValue)
                    || "y".equalsIgnoreCase(stringValue)
                    || "1".equals(stringValue);
        }
        return false;
    }
}
