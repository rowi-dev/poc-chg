package com.example.gbpssync.config;

import com.example.gbpssync.domain.TableDefinition;
import com.example.gbpssync.domain.TableRegistry;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TableRegistryConfig {

    @Bean
    TableRegistry tableRegistry() {
        Map<String, TableDefinition> definitions = new LinkedHashMap<>();

        definitions.put("PRODUCT", new TableDefinition(
                "PRODUCT",
                List.of("COUNTRY_CODE", "PRODUCT_CODE"),
                Set.of(
                        "INTERFACE_NAME", "RULE_ID", "PRODUCT_DERIVE_PRIORITY", "UPDATED_DATE",
                        "CREATED_DATE", "PRODUCT_LEVEL", "PRODUCT_CODE", "COUNTRY_CODE", "ONLINE_PRODUCT"
                )));

        definitions.put("RULES", new TableDefinition(
                "RULES",
                List.of("RULE_ID", "RULE_SEQ_NUM"),
                Set.of(
                        "RULE_ID", "OPERATOR", "RULE_TYPE", "CREATED_DATE", "UPDATED_DATE",
                        "RULE_SEQ_NUM", "ATTRIBUTE_ID", "LOGICAL", "VALUE"
                )));

        definitions.put("CHARGE_CODE", new TableDefinition(
                "CHARGE_CODE",
                List.of("COUNTRY_CODE", "PRODUCT_CODE", "CHARGE_CODE"),
                Set.of(
                        "INTERFACE_NAME", "TAX_TYPE_CODE", "DESCRIPTION", "UPDATED_DATE",
                        "CREATED_DATE", "PRODUCT_CODE", "CHARGE_CODE", "COUNTRY_CODE"
                )));

        definitions.put("CHARGE_METHOD", new TableDefinition(
                "CHARGE_METHOD",
                List.of("COUNTRY_CODE", "PRODUCT_CODE", "CHARGE_CODE", "COMPUTATION_METHOD"),
                Set.of(
                        "INTERFACE_NAME", "CHARGE_ON1", "CHARGE_ON2", "UPDATED_DATE",
                        "CREATED_DATE", "CHARGE_CODE", "PRODUCT_CODE", "COUNTRY_CODE", "COMPUTATION_METHOD"
                )));

        definitions.put("PRODUCT_PL_ACCOUNT", new TableDefinition(
                "PRODUCT_PL_ACCOUNT",
                List.of("COUNTRY_CODE", "BRANCH_CODE", "PRODUCT_CODE", "CHARGE_CODE", "CURRENCY_CODE"),
                Set.of(
                        "INTERFACE_NAME", "UPDATED_DATE", "CREATED_DATE", "PL_ACCOUNT", "BRANCH_CODE",
                        "CURRENCY_CODE", "PRODUCT_CODE", "CHARGE_CODE", "COUNTRY_CODE"
                )));

        return new TableRegistry(definitions);
    }
}
