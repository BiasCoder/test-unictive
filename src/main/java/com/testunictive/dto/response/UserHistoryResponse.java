package com.testunictive.dto.response;

import java.time.Instant;

public record UserHistoryResponse(
        Number revisionNumber,
        Instant revisionTime,
        String actor,
        String operation,
        UserHistorySnapshotResponse before,
        UserHistorySnapshotResponse after
) {
}
