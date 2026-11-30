

package com.aircall.dashboard.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.aircall.dashboard.model.Call;
import com.aircall.dashboard.model.Note;
import com.aircall.dashboard.repository.CallRepository;

@Service
public class CallService {

    private final CallRepository callRepository;

    public CallService(CallRepository callRepository) {
        this.callRepository = callRepository;
    }

    public List<Call> getAllCalls() {
        return callRepository.findAll().stream()
                .filter(call -> !call.isArchived())
                .toList();
    }

    public Optional<Call> getCallById(String id) {
        return callRepository.findById(id);
    }

    public Optional<Call> archiveCall(String id) {
        return callRepository.findById(id).map(call -> {
            call.setArchived(true);
            callRepository.save(call);
            return call;
        });
    }

    public Optional<Note> addNote(String callId, String content) {
        return callRepository.findById(callId).map(call -> {
            String noteId = "note-" + UUID.randomUUID().toString().substring(0, 6);
            Note newNote = new Note(noteId, callId, content);
            call.addNote(newNote);
            callRepository.save(call);
            return newNote;
        });
    }
}