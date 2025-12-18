package honeyjoy.model.inventory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

public class Ingredient {
    private String id; // Mã nguyên liệu
    private String name; // Tên
    private String unit; // Đơn vị tính (kg, lit, quả,...)
    //private double stockQty; // Số lượng tồn kho hiện tại --> (thay đổi xuống dòng code dưới)
    // Thay vì 1 biến double, ta dùng List các lô hàng
    private List<IngredientBatch> batches;

    // Contructor
    public Ingredient(String id, String name, String unit, double stockQty) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        //this.stockQty = stockQty;
        this.batches = new ArrayList<>();
    }

    // 1. NHẬP KHO: Tạo lô mới thêm vào danh sách
    public void importStock(String batchCode, double amount, int shelfLifeDays, double totalImportCost) {
        // Truyền ID và Name của nguyên liệu vào Batch để phục vụ báo cáo sau này
        IngredientBatch newBatch = new IngredientBatch(
                batchCode,
                this.id,    // <--- Truyền ID cha xuống con
                this.name,  // <--- Truyền Tên cha xuống con
                amount,
                LocalDate.now(),
                shelfLifeDays,
                totalImportCost
        );
        this.batches.add(newBatch);

        // Sắp xếp lại: Lô nào hết hạn trước thì đẩy lên đầu danh sách (FIFO)
        this.batches.sort(Comparator.comparing(IngredientBatch::getExpDate));
    }

    // 2. XUẤT KHO (Logic FIFO - Khó nhất)
    // Tự động tìm lô cũ nhất để trừ
    public boolean deductStock(double amountNeeded) {
        // Kiểm tra tổng tồn kho có đủ không trước
        if (getTotalStock() < amountNeeded) {
            return false;
        }

        double remainingToDeduct = amountNeeded;

        // Duyệt qua từng lô (đã sắp xếp cũ -> mới)
        for (IngredientBatch batch : batches) {
            if (batch.isOutOfStock() || batch.isExpired()) continue; // Bỏ qua lô hết hàng hoặc hết hạn

            // Trừ từ lô hiện tại
            double deducted = batch.deduct(remainingToDeduct);
            remainingToDeduct -= deducted;

            // Nếu đã trừ đủ thì dừng
            if (remainingToDeduct <= 0) break;
        }

        // Dọn dẹp: Xóa các lô đã hết hàng để nhẹ bộ nhớ
        cleanupEmptyBatches();
        return true;
    }

    // Hàm tính tổng tồn kho (cộng tổng các lô lại)
    public double getTotalStock() {
        double total = 0;
        for (IngredientBatch batch : batches) {
            // Chỉ tính các lô chưa hết hạn
            if (!batch.isExpired()) {
                total += batch.getCurrentQty();
            }
        }
        return total;
    }

    private void cleanupEmptyBatches() {
        batches.removeIf(IngredientBatch::isOutOfStock);
    }

    // Hàm xóa lô (Dành cho Manager)
    public boolean removeBatch(String batchCode) {
        return batches.removeIf(b -> b.getBatchCode().equals(batchCode));
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getUnit() { return unit; }

    // Getter này quan trọng cho InventoryService kiểm tra Hạn sử dụng
    public List<IngredientBatch> getBatches() {
        return batches;
    }

    // Setter
    public void setName(String name) {
        this.name = name;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

}
