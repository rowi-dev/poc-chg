package com.example.gbpssync.sql;

import java.util.Map;

public record SqlStatement(
        String sql,
        Map<String, Object> params
) {
}
