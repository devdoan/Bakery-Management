package honeyjoy.model.note;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class StickyNote {
    private String id;
    private String senderId;
    private String senderName;
    private List<String> receiverIds; // Danh sách người nhận
    private String content;
    private String createdDate;

    // Key: UserID, Value: true (đã đọc) / false (chưa đọc)
    private Map<String, Boolean> readStatus = new HashMap<>();

    // Key: UserID, Value: Thời gian xóa (String). Nếu có trong Map này nghĩa là đã xóa khỏi hiển thị.
    private Map<String, String> deletedStatus = new HashMap<>();

    // Vị trí hiển thị (để khi mở lại app nó vẫn nằm chỗ cũ)
    private int x = 50;
    private int y = 50;
    private String colorHex; // Màu của note

    public StickyNote(String senderId, String senderName, List<String> receiverIds, String content) {
        this.id = UUID.randomUUID().toString();
        this.senderId = senderId;
        this.senderName = senderName;
        this.receiverIds = receiverIds;
        this.content = content;
        this.createdDate = LocalDateTime.now().toString();
        this.colorHex = "#f1c40f"; // Mặc định màu vàng note

        // Khởi tạo trạng thái
        for (String rid : receiverIds) {
            readStatus.put(rid, false);
        }
    }

    // --- Logic nghiệp vụ ---
    public boolean isDeletedFor(String userId) {
        return deletedStatus.containsKey(userId);
    }

    public void markDeleted(String userId) {
        // Lưu lại thời gian xóa
        deletedStatus.put(userId, LocalDateTime.now().toString());
    }

    public boolean isReadBy(String userId) {
        return readStatus.getOrDefault(userId, false);
    }

    public void markRead(String userId) {
        readStatus.put(userId, true);
    }

    // Getters & Setters
    public String getId() { return id; }
    public String getSenderId() { return senderId; }
    public String getContent() { return content; }
    public List<String> getReceiverIds() { return receiverIds; }
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    public String getColorHex() { return colorHex; }
    public String getCreatedDate() { return createdDate; }
    public String getSenderName() { return senderName; }
    public Map<String, String> getDeletedStatus() { return deletedStatus; }
}