package com.aircall.dashboard.dto;

import java.time.Instant;
import com.aircall.dashboard.model.Call;
import com.fasterxml.jackson.annotation.JsonProperty;

public record CallResponse(
        String id,
        String direction,
        String from,
        String to,
        @JsonProperty("call_type") String callType,
        int duration,
        @JsonProperty("is_archived") boolean isArchived,
        @JsonProperty("created_at") Instant createdAt) {

    public static CallResponse of(Call call) {
        return new CallResponse(
                call.getId(),
                call.getDirection(),
                call.getFrom(),
                call.getTo(),
                call.getCallType(),
                call.getDuration(),
                call.isArchived(),
                call.getCreatedAt()
        );
    }
}