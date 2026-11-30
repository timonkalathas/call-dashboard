package com.aircall.dashboard.dto;

import java.time.Instant;
import java.util.List;
import com.aircall.dashboard.model.Call;
import com.fasterxml.jackson.annotation.JsonProperty;

public record CallDetailResponse(
        String id,
        String direction,
        String from,
        String to,
        @JsonProperty("call_type") String callType,
        int duration,
        @JsonProperty("is_archived") boolean isArchived,
        @JsonProperty("created_at") Instant createdAt,
        List<NoteResponse> notes) {

    public static CallDetailResponse of(Call call) {
        List<NoteResponse> noteResponses = call.getNotes().stream()
                .map(NoteResponse::of)
                .toList();
        return new CallDetailResponse(
                call.getId(),
                call.getDirection(),
                call.getFrom(),
                call.getTo(),
                call.getCallType(),
                call.getDuration(),
                call.isArchived(),
                call.getCreatedAt(),
                noteResponses
        );
    }
}