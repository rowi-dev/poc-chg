package com.example.gbpssync.service;

import com.example.gbpssync.api.GbpsPayload;
import com.example.gbpssync.domain.ActionType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Map;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class AuditRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public AuditRepository(NamedParameterJdbcTemplate jdbcTemplate, ObjectMapper objectMapper, Clock clock) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper.copy()
                .configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true)
                .configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);
        this.clock = clock;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean registerMessage(GbpsPayload payload) {
        try {
            jdbcTemplate.update("""
                    INSERT INTO gbps_message_log
                        (msg_id, country_code, target_system, status, payload_hash, raw_payload, received_at)
                    VALUES
                        (:msgId, :countryCode, :targetSystem, :status, :payloadHash, CAST(:rawPayload AS jsonb), :receivedAt)
                    """, new MapSqlParameterSource()
                    .addValue("msgId", payload.header().msgId())
                    .addValue("countryCode", payload.header().countryCode())
                    .addValue("targetSystem", payload.header().targetSystem())
                    .addValue("status", "RECEIVED")
                    .addValue("payloadHash", payloadHash(payload))
                    .addValue("rawPayload", asJson(payload))
                    .addValue("receivedAt", OffsetDateTime.now(clock)));
            return true;
        } catch (DuplicateKeyException exception) {
            return false;
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markCompleted(String msgId, int processedCount) {
        jdbcTemplate.update("""
                UPDATE gbps_message_log
                   SET status = :status,
                       processed_count = :processedCount,
                       completed_at = :completedAt,
                       error_message = NULL
                 WHERE msg_id = :msgId
                """, Map.of(
                "status", "COMPLETED",
                "processedCount", processedCount,
                "completedAt", OffsetDateTime.now(clock),
                "msgId", msgId
        ));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailed(String msgId, Exception exception) {
        jdbcTemplate.update("""
                UPDATE gbps_message_log
                   SET status = :status,
                       completed_at = :completedAt,
                       error_message = :errorMessage
                 WHERE msg_id = :msgId
                """, Map.of(
                "status", "FAILED",
                "completedAt", OffsetDateTime.now(clock),
                "errorMessage", truncate(exception.getMessage()),
                "msgId", msgId
        ));
    }

    public void logChange(String msgId, String tableName, ActionType action, int affectedRows) {
        jdbcTemplate.update("""
                INSERT INTO gbps_change_log
                    (msg_id, table_name, action_name, affected_rows, logged_at)
                VALUES
                    (:msgId, :tableName, :actionName, :affectedRows, :loggedAt)
                """, Map.of(
                "msgId", msgId,
                "tableName", tableName,
                "actionName", action.name(),
                "affectedRows", affectedRows,
                "loggedAt", OffsetDateTime.now(clock)
        ));
    }

    private String payloadHash(GbpsPayload payload) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(asJson(payload).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 should be available", exception);
        }
    }

    private String asJson(GbpsPayload payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize GBPS payload", exception);
        }
    }

    private String truncate(String message) {
        if (message == null) {
            return "Unknown error";
        }
        return message.length() <= 1000 ? message : message.substring(0, 1000);
    }
}
