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

    // Gửi note mới
    public void sendNote(StickyNote note) {
        notes.add(note);
        save();
    }

    // Cập nhật vị trí hoặc trạng thái
    public void updateNote(StickyNote note) {
        // Vì note là tham chiếu trong list nên chỉ cần save lại
        save();
    }

    // Lấy danh sách note hiển thị cho người dùng (Stickies trên màn hình)
    public List<StickyNote> getActiveNotesForUser(String userId) {
        return notes.stream()
                .filter(n -> n.getReceiverIds().contains(userId)) // Là người nhận
                .filter(n -> !n.isDeletedFor(userId))             // Chưa xóa
                .collect(Collectors.toList());
    }

    // Lấy danh sách cho Manager (Xem tất cả) hoặc Sender (Xem note mình gửi)
    public List<StickyNote> getHistoryNotes(String userId, boolean isManager) {
        if (isManager) {
            return new ArrayList<>(notes); // Manager thấy hết
        }
        return notes.stream()
                .filter(n -> n.getSenderId().equals(userId))
                .filter(n -> !n.isDeletedFor(userId)) // Sender cũng có thể xóa khỏi list của mình
                .collect(Collectors.toList());
    }
}