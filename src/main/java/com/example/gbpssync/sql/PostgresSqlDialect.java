package com.example.gbpssync.sql;

import com.example.gbpssync.domain.TableDefinition;
import com.example.gbpssync.service.PayloadValidationException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class PostgresSqlDialect implements SqlDialect {

    @Override
    public SqlStatement insert(TableDefinition definition, Map<String, Object> normalizedMetaData) {
        List<String> columns = List.copyOf(normalizedMetaData.keySet());
        String columnSql = String.join(", ", columns);
        String valueSql = columns.stream()
                .map(column -> ":" + column)
                .collect(Collectors.joining(", "));

        String nonKeyAssignments = columns.stream()
                .filter(column -> !definition.keyColumns().contains(column))
                .map(column -> column + " = EXCLUDED." + column)
                .collect(Collectors.joining(", "));

        StringBuilder sql = new StringBuilder()
                .append("INSERT INTO ")
                .append(definition.tableName())
                .append(" (")
                .append(columnSql)
                .append(") VALUES (")
                .append(valueSql)
                .append(") ON CONFLICT (")
                .append(String.join(", ", definition.keyColumns()))
                .append(") ");

        if (nonKeyAssignments.isBlank()) {
            sql.append("DO NOTHING");
        } else {
            sql.append("DO UPDATE SET ").append(nonKeyAssignments);
        }

        return new SqlStatement(sql.toString(), normalizedMetaData);
    }

    @Override
    public SqlStatement update(TableDefinition definition, Map<String, Object> normalizedMetaData) {
        List<String> mutableColumns = normalizedMetaData.keySet().stream()
                .filter(column -> !definition.keyColumns().contains(column))
                .toList();

        if (mutableColumns.isEmpty()) {
            throw new PayloadValidationException("UPDATE must contain at least one non-key column for table " + definition.tableName());
        }

        String setClause = mutableColumns.stream()
                .map(column -> column + " = :" + column)
                .collect(Collectors.joining(", "));

        return new SqlStatement(
                "UPDATE " + definition.tableName() + " SET " + setClause + whereClause(definition.keyColumns()),
                normalizedMetaData
        );
    }

    @Override
    public SqlStatement delete(TableDefinition definition, Map<String, Object> normalizedMetaData) {
        Map<String, Object> keyParams = new LinkedHashMap<>();
        for (String keyColumn : definition.keyColumns()) {
            keyParams.put(keyColumn, normalizedMetaData.get(keyColumn));
        }
        return new SqlStatement(
                "DELETE FROM " + definition.tableName() + whereClause(definition.keyColumns()),
                keyParams
        );
    }

    private String whereClause(List<String> keyColumns) {
        StringJoiner joiner = new StringJoiner(" AND ", " WHERE ", "");
        for (String keyColumn : keyColumns) {
            joiner.add(keyColumn + " = :" + keyColumn);
        }
        return joiner.toString();
    }
}
