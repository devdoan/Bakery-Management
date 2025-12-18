package honeyjoy.model.inventory;

import java.time.LocalDate;

public class Batch {
    private final  String batchCode;       // Mã lô (VD: LOT-20251215-01)
    private final String productId;       // Lô này chứa sản phẩm nào (ID của Cake)
    private final LocalDate mfgDate;      // Ngày sản xuất (Manufacturing Date)
    private  LocalDate expDate;      // Hạn sử dụng (Expiry Date)
    private final int initialQty;         // Số lượng ban đầu làm ra
    private int currentQty;         // Số lượng hiện còn lại

    public Batch(String batchCode, String productId, LocalDate mfgDate, int shelfLifeDays, int initialQty) {
        this.batchCode = batchCode;
        this.productId = productId;
        this.mfgDate = mfgDate;
        this.expDate = mfgDate.plusDays(shelfLifeDays); // Tự động tính hạn sử dụng
        this.initialQty = initialQty;
        this.currentQty = initialQty;
    }

    // --- LOGIC MỚI: Trừ kho khi bán hàng ---
    // Trả về số lượng thực tế trừ được (để hỗ trợ FIFO bên Product)
    public int deduct(int amountNeeded) {
        if (amountNeeded < 0) {
            throw new IllegalArgumentException("Số lượng trừ không thể âm!");
        }

        // Chỉ trừ nếu chưa hết hạn (Logic an toàn)
        if (isExpired()) {
            // Tùy chọn: Có thể throw exception hoặc return 0 để báo hiệu lô này hỏng
            return 0;
        }

        if (currentQty >= amountNeeded) {
            currentQty -= amountNeeded;
            return amountNeeded;
        } else {
            int deducted = currentQty;
            currentQty = 0;
            return deducted;
        }
    }

    // Kiểm tra xem lô này đã hết hạn chưa
    public boolean isExpired() {
        return LocalDate.now().isAfter(expDate);
    }

    public boolean isOutOfStock() {
        return currentQty <= 0;
    }

    // 1. Điều chỉnh số lượng (+/-)
    public void adjustQuantity(int amount) {
        this.currentQty += amount;
        if (this.currentQty < 0) this.currentQty = 0;
    }

    // 2. Sửa hạn sử dụng
    public void setExpDate(LocalDate newDate) {
        this.expDate = newDate;
    }

    // Getters
    public String getBatchCode() { return batchCode; }
    public String getProductId() { return productId; }
    public int getCurrentQty() { return currentQty; }
    public LocalDate getExpDate() { return expDate; }
    public LocalDate getMfgDate() { return mfgDate; }
    public int getInitialQty() { return initialQty; }


}
