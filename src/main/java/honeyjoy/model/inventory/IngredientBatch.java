package honeyjoy.model.inventory;

import java.time.LocalDate;

public class IngredientBatch {
    private String batchCode;       // Mã lô (VD: LOT-20251215-01)
    private String ingredientId;    // Lô này chứa nguyên liệu nào (ID của Ingredient)
    private String ingredientName;  // Lô này chứa nguyên liệu nào (Name của Ingredient0
    private double currentQty;      // Số lượng hiện còn lại
    private double initialQty;      // Số lượng ban đầu (để lưu trữ lịch sử)
    private LocalDate receivedDate; // Ngày nhập kho
    private LocalDate expDate;      // Ngày hết hạn
    private double totalImportCost; // Tổng tiền nhập của cả lô này (VD: 5.000.000 vnđ)
    private double pricePerUnit; // Giá tiền trên 1 đơn vị (VD: 20k/1kg)

    // Cập nhật Constructor
    public IngredientBatch(String batchCode, String ingredientId, String ingredientName,
                           double quantity, LocalDate receivedDate, int shelfLifeDays,
                           double totalImportCost) {
        this.batchCode = batchCode;
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
        this.initialQty = quantity;
        this.currentQty = quantity;
        this.receivedDate = receivedDate;
        this.expDate = receivedDate.plusDays(shelfLifeDays);

        this.totalImportCost = totalImportCost;
        this.pricePerUnit = (quantity > 0) ? (totalImportCost / quantity) : 0;
    }

    // Trừ số lượng trong lô này
    // Trả về số lượng thực tế trừ được
    public double deduct(double amountNeeded) {
        if (currentQty >= amountNeeded) {
            currentQty -= amountNeeded;
            return amountNeeded; // Trừ đủ
        } else {
            double deducted = currentQty;
            currentQty = 0; // Lô này hết sạch
            return deducted; // Chỉ trừ được bao nhiêu đây thôi
        }
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(expDate);
    }

    public boolean isOutOfStock() {
        return currentQty <= 0;
    }

    // --- THÊM HÀM NÀY ĐỂ ĐIỀU CHỈNH TRỰC TIẾP ---
    public void adjustQuantity(double amount) {
        this.currentQty += amount;
        // Đảm bảo không bị âm
        if (this.currentQty < 0) {
            this.currentQty = 0;
        }
    }

    // --- THÊM HÀM NÀY ĐỂ SỬA NGÀY HẾT HẠN ---
    public void setExpDate(LocalDate newDate) {
        this.expDate = newDate;
    }

    // Getters
    public double getCurrentQty() { return currentQty; }
    public LocalDate getExpDate() { return expDate; }
    public LocalDate getReceivedDate() { return receivedDate; }
    public String getBatchCode() { return batchCode; }
    public String getIngredientId() { return ingredientId; }
    public String getIngredientName() { return ingredientName; }
    public double getInitialQty() {return initialQty;}
}
