package honeyjoy.service;

import com.google.gson.reflect.TypeToken;
import honeyjoy.model.note.StickyNote;
import honeyjoy.util.JsonFileHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class NoteService {
    private List<StickyNote> notes;
    private static final String NOTE_FILE = "data/notes.json";

    public NoteService() {
        this.notes = new ArrayList<>();
        loadData();
    }

    private void loadData() {
        JsonFileHandler.ensureDataDirectoryExists();
        List<StickyNote> loaded = JsonFileHandler.loadFromFile(NOTE_FILE, new TypeToken<List<StickyNote>>(){}.getType());
        if (loaded != null) this.notes = loaded;
    }

    private void save() {
        JsonFileHandler.saveToFile(notes, NOTE_FILE);
    }

    public void sendNote(StickyNote note) {
        notes.add(note);
        save();
    }

    public void updateNote(StickyNote note) {
        save();
    }

    // [MỚI] Thu hồi Note
    public void recallNote(String noteId, String byId, String byName) {
        StickyNote target = notes.stream().filter(n -> n.getId().equals(noteId)).findFirst().orElse(null);
        if (target != null) {
            target.recall(byId, byName);
            save();
        }
    }

    // [MỚI] Mở lại note đã tắt (Ghim lại lên màn hình)
    public void reopenNote(String noteId, String userId) {
        StickyNote target = notes.stream().filter(n -> n.getId().equals(noteId)).findFirst().orElse(null);
        if (target != null) {
            target.reopenDisplay(userId);
            save();
        }
    }

    // Lấy note hiển thị trên màn hình (Phải chưa bị thu hồi & Chưa bị tắt)
    public List<StickyNote> getActiveNotesForUser(String userId) {
        return notes.stream()
                .filter(n -> n.getReceiverIds().contains(userId))
                .filter(n -> !n.isRecalled())           // Chưa bị thu hồi
                .filter(n -> !n.isClosedFor(userId))    // Chưa bị tắt thủ công
                .collect(Collectors.toList());
    }

    // Lấy danh sách note ĐẾN (Inbox) - Để quản lý mở lại
    public List<StickyNote> getInboxNotes(String userId) {
        return notes.stream()
                .filter(n -> n.getReceiverIds().contains(userId))
                .filter(n -> !n.isRecalled()) // Note bị thu hồi thì khỏi mở lại
                .collect(Collectors.toList());
    }

    // Lấy lịch sử gửi (Sent) hoặc Quản lý tất cả
    public List<StickyNote> getHistoryNotes(String userId, boolean isManager) {
        if (isManager) return new ArrayList<>(notes);
        return notes.stream()
                .filter(n -> n.getSenderId().equals(userId))
                .collect(Collectors.toList());
    }
}