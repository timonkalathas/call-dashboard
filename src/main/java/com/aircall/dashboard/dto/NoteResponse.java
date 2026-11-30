package com.aircall.dashboard.dto;

import com.aircall.dashboard.model.Note;

public record NoteResponse(String id, String content) {
    public static NoteResponse of(Note note) {
        return new NoteResponse(note.getId(), note.getContent());
    }
}