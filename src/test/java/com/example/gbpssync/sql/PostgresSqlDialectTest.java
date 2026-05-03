package com.example.gbpssync.sql;

import com.example.gbpssync.domain.TableDefinition;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PostgresSqlDialectTest {

    private final PostgresSqlDialect dialect = new PostgresSqlDialect();

    @Test
    void buildsUpsertForInsert() {
        TableDefinition definition = new TableDefinition(
                "PRODUCT",
                List.of("COUNTRY_CODE", "PRODUCT_CODE"),
                Set.of("COUNTRY_CODE", "PRODUCT_CODE", "ONLINE_PRODUCT")
        );

        Map<String, Object> metaData = new LinkedHashMap<>();
        metaData.put("COUNTRY_CODE", "SG");
        metaData.put("PRODUCT_CODE", "IBNKTEST001");
        metaData.put("ONLINE_PRODUCT", "1");

        SqlStatement statement = dialect.insert(definition, metaData);

        assertThat(statement.sql()).isEqualTo(
                "INSERT INTO PRODUCT (COUNTRY_CODE, PRODUCT_CODE, ONLINE_PRODUCT) VALUES (:COUNTRY_CODE, :PRODUCT_CODE, :ONLINE_PRODUCT) "
                        + "ON CONFLICT (COUNTRY_CODE, PRODUCT_CODE) DO UPDATE SET ONLINE_PRODUCT = EXCLUDED.ONLINE_PRODUCT"
        );
    }

    @Test
    void buildsDeleteUsingOnlyKeys() {
        TableDefinition definition = new TableDefinition(
                "PRODUCT",
                List.of("COUNTRY_CODE", "PRODUCT_CODE"),
                Set.of("COUNTRY_CODE", "PRODUCT_CODE", "ONLINE_PRODUCT")
        );

        Map<String, Object> metaData = new LinkedHashMap<>();
        metaData.put("COUNTRY_CODE", "SG");
        metaData.put("PRODUCT_CODE", "IBNKTEST001");
        metaData.put("ONLINE_PRODUCT", "1");

        SqlStatement statement = dialect.delete(definition, metaData);

        assertThat(statement.sql()).isEqualTo("DELETE FROM PRODUCT WHERE COUNTRY_CODE = :COUNTRY_CODE AND PRODUCT_CODE = :PRODUCT_CODE");
        assertThat(statement.params()).containsOnlyKeys("COUNTRY_CODE", "PRODUCT_CODE");
    }
}
