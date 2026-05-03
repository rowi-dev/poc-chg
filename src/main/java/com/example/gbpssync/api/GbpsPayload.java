package com.example.gbpssync.api;

import com.example.gbpssync.domain.ActionType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = false)
public record GbpsPayload(
        @Valid @NotNull Header header,
        @Valid ErrorBlock error,
        @Valid @NotEmpty List<GbpsChange> data
) {

    @JsonIgnoreProperties(ignoreUnknown = false)
    public record Header(
            @JsonProperty("isRetry") boolean retry,
            @JsonProperty("PRODUCT_CATEGORY") String productCategory,
            @JsonProperty("msgId") @NotBlank String msgId,
            @JsonProperty("isRefreshCache") boolean refreshCache,
            @JsonProperty("targetSystem") @NotBlank String targetSystem,
            @JsonProperty("COUNTRY_CODE") @NotBlank String countryCode
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = false)
    public record ErrorBlock(
            @JsonProperty("haserror") Object hasError
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = false)
    public record GbpsChange(
            @NotNull @NotEmpty Map<String, Object> metaData,
            @NotBlank String keyid,
            @NotNull ActionType action,
            @JsonProperty("tableName") @NotBlank String tableName
    ) {
    }
}
