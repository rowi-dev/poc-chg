package com.example.gbpssync.sql;

import com.example.gbpssync.domain.TableDefinition;
import java.util.Map;

public interface SqlDialect {

    SqlStatement insert(TableDefinition definition, Map<String, Object> normalizedMetaData);

    SqlStatement update(TableDefinition definition, Map<String, Object> normalizedMetaData);

    SqlStatement delete(TableDefinition definition, Map<String, Object> normalizedMetaData);
}
