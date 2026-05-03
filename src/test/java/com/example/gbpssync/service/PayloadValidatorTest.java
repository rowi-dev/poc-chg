package com.example.gbpssync.service;

import com.example.gbpssync.api.GbpsPayload;
import com.example.gbpssync.domain.ActionType;
import com.example.gbpssync.domain.TableDefinition;
import com.example.gbpssync.domain.TableRegistry;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PayloadValidatorTest {

    private final PayloadValidator validator = new PayloadValidator(new TableRegistry(Map.of(
            "PRODUCT", new TableDefinition(
                    "PRODUCT",
                    List.of("COUNTRY_CODE", "PRODUCT_CODE"),
                    Set.of("COUNTRY_CODE", "PRODUCT_CODE", "UPDATED_DATE", "ONLINE_PRODUCT")
            )
    )));

    @Test
    void acceptsWhitelistedPayload() {
        GbpsPayload payload = new GbpsPayload(
                new GbpsPayload.Header(false, "ALL", "msg-1", false, "ONPREM", "SG"),
                new GbpsPayload.ErrorBlock(null),
                List.of(new GbpsPayload.GbpsChange(
                        Map.of(
                                "COUNTRY_CODE", "SG",
                                "PRODUCT_CODE", "IBNKTEST001",
                                "UPDATED_DATE", "CURRENT_TIMESTAMP",
                                "ONLINE_PRODUCT", "1"
                        ),
                        "COUNTRY_CODE,PRODUCT_CODE",
                        ActionType.UPDATE,
                        "PRODUCT"
                ))
        );

        assertThatCode(() -> validator.validate(payload)).doesNotThrowAnyException();
    }

    @Test
    void rejectsUnexpectedColumn() {
        GbpsPayload payload = new GbpsPayload(
                new GbpsPayload.Header(false, "ALL", "msg-1", false, "ONPREM", "SG"),
                new GbpsPayload.ErrorBlock(null),
                List.of(new GbpsPayload.GbpsChange(
                        Map.of(
                                "COUNTRY_CODE", "SG",
                                "PRODUCT_CODE", "IBNKTEST001",
                                "HACK_COLUMN", "x"
                        ),
                        "COUNTRY_CODE,PRODUCT_CODE",
                        ActionType.UPDATE,
                        "PRODUCT"
                ))
        );

        assertThatThrownBy(() -> validator.validate(payload))
                .isInstanceOf(PayloadValidationException.class)
                .hasMessageContaining("not whitelisted");
    }
}
