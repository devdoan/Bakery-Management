package honeyjoy.model.note;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class StickyNote {
    private String id;
    private String senderId;
    private String senderName;
    private List<String> receiverIds;
    private String content;
    private String createdDate;

    // Khởi tạo ngay tại đây
    private Map<String, Boolean> readStatus = new HashMap<>();
    private Map<String, String> closedStatus = new HashMap<>();

    // Thông tin thu hồi
    private boolean isRecalled = false;
    private String recalledBy = null;
    private String recalledAt = null;
    private Map<String, Boolean> readBeforeRecall = new HashMap<>();

    private int x = 50;
    private int y = 50;
    private String colorHex;

    // [QUAN TRỌNG 1] Constructor mặc định (No-args)
    // Gson CẦN cái này để chạy các dòng "new HashMap<>()" ở trên
    public StickyNote() {
        this.colorHex = "#f1c40f";
        this.createdDate = LocalDateTime.now().toString();
    }

    public StickyNote(String senderId, String senderName, List<String> receiverIds, String content) {
        this(); // Gọi constructor mặc định để init các Map
        this.id = UUID.randomUUID().toString();
        this.senderId = senderId;
        this.senderName = senderName;
        this.receiverIds = receiverIds;
        this.content = content;

        for (String rid : receiverIds) {
            readStatus.put(rid, false);
        }
    }

    // [QUAN TRỌNG 2] Các hàm getter/checker phải kiểm tra null (Defensive Programming)
    // Để xử lý dữ liệu cũ từ file JSON

    public boolean isClosedFor(String userId) {
        if (closedStatus == null) closedStatus = new HashMap<>(); // Tự sửa nếu null
        return closedStatus.containsKey(userId);
    }

    public void closeDisplay(String userId) {
        if (closedStatus == null) closedStatus = new HashMap<>();
        closedStatus.put(userId, LocalDateTime.now().toString());
    }

    public void reopenDisplay(String userId) {
        if (closedStatus == null) closedStatus = new HashMap<>();
        closedStatus.remove(userId);
    }

    public boolean isReadBy(String userId) {
        if (readStatus == null) readStatus = new HashMap<>();
        return readStatus.getOrDefault(userId, false);
    }

    public void markRead(String userId) {
        if (readStatus == null) readStatus = new HashMap<>();
        readStatus.put(userId, true);
    }

    public void recall(String byWhoId, String byWhoName) {
        this.isRecalled = true;
        this.recalledBy = byWhoName;
        this.recalledAt = LocalDateTime.now().toString();

        if (readBeforeRecall == null) readBeforeRecall = new HashMap<>();
        if (readStatus != null) this.readBeforeRecall.putAll(this.readStatus);
    }

    public String getRecallStatusDetail(String receiverId) {
        if (!isRecalled) return "-";
        if (readBeforeRecall == null) readBeforeRecall = new HashMap<>();
        boolean wasRead = readBeforeRecall.getOrDefault(receiverId, false);
        return "Thu hồi bởi " + recalledBy + " (" + (wasRead ? "Đã đọc" : "Chưa đọc") + ")";
    }

    // Getters / Setters cơ bản
    public String getId() { return id; }
    public String getSenderId() { return senderId; }
    public String getSenderName() { return senderName; }
    public List<String> getReceiverIds() { return receiverIds; }
    public String getContent() { return content; }
    public String getCreatedDate() { return createdDate; }
    public boolean isRecalled() { return isRecalled; }
    public String getRecalledBy() { return recalledBy; }
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    public String getColorHex() { return colorHex; }
}