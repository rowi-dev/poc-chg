package com.example.gbpssync.domain;

import java.util.List;
import java.util.Set;

public record TableDefinition(
        String tableName,
        List<String> keyColumns,
        Set<String> allowedColumns
) {
}
