package com.example.gbpssync.domain;

import com.example.gbpssync.service.PayloadValidationException;
import java.util.Map;

public class TableRegistry {

    private final Map<String, TableDefinition> definitions;

    public TableRegistry(Map<String, TableDefinition> definitions) {
        this.definitions = Map.copyOf(definitions);
    }

    public TableDefinition getRequired(String tableName) {
        TableDefinition definition = definitions.get(tableName);
        if (definition == null) {
            throw new PayloadValidationException("Unsupported table: " + tableName);
        }
        return definition;
    }
}
