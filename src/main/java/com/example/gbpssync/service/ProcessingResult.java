package com.example.gbpssync.service;

import java.time.OffsetDateTime;

public record ProcessingResult(
        String msgId,
        String status,
        int processedCount,
        OffsetDateTime processedAt
) {
}
