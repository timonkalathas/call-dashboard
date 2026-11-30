package com.aircall.dashboard.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aircall.dashboard.dto.CallDetailResponse;
import com.aircall.dashboard.dto.CallResponse;
import com.aircall.dashboard.dto.NoteRequest;
import com.aircall.dashboard.dto.NoteResponse;
import com.aircall.dashboard.exception.CallNotFoundException;
import com.aircall.dashboard.service.CallService;

@RestController
@RequestMapping("/calls")
public class CallController {

    private final CallService callService;

    public CallController(CallService callService) {
        this.callService = callService;
    }

    @GetMapping
    public Map<String, List<CallResponse>> getAllCalls() {
        List<CallResponse> calls = callService.getAllCalls().stream()
                .map(CallResponse::of)
                .toList();
        return Map.of("calls", calls);
    }

    @GetMapping("/{callId}")
    public CallDetailResponse getCallById(@PathVariable String callId) {
        return callService.getCallById(callId)
                .map(CallDetailResponse::of)
                .orElseThrow(CallNotFoundException::new);
    }

    @PatchMapping("/{callId}/archive")
    public CallResponse archiveCall(@PathVariable String callId) {
        return callService.archiveCall(callId)
                .map(CallResponse::of)
                .orElseThrow(CallNotFoundException::new);
    }

    @PostMapping("/{callId}/notes")
    public ResponseEntity<?> addNoteToCall(
            @PathVariable String callId,
            @RequestBody(required = false) NoteRequest request) {

        if (request == null || request.content() == null || request.content().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Content is required"));
        }

        NoteResponse note = callService.addNote(callId, request.content())
                .map(NoteResponse::of)
                .orElseThrow(CallNotFoundException::new);

        return ResponseEntity.status(HttpStatus.CREATED).body(note);
    }
}