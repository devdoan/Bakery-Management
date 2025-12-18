package honeyjoy.model.products;

import honeyjoy.model.enums.ProductType;

import honeyjoy.model.inventory.Batch;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Lớp trung gian cho những thứ "Sờ nắn được" và "Có tồn kho"
public abstract class TangibleProduct extends Product {
    // List lô hàng chuyển về đây
    protected List<Batch> productBatches = new ArrayList<>();

    public TangibleProduct(String id, String name, double basePrice, ProductType type) {
        super(id, name, basePrice, type);
    }

    // 1. NHẬP KHO (Thêm lô mới)
    public void addBatch(Batch newBatch) {
        this.productBatches.add(newBatch);
        // Sắp xếp lô hết hạn trước lên đầu (FIFO)
        this.productBatches.sort(Comparator.comparing(Batch::getExpDate));
    }

    // 2. XUẤT KHO (Trừ hàng theo FIFO)
    public boolean deductStock(int quantityNeeded) {
        if (getTotalStock() < quantityNeeded) {
            return false;
        }

        int remainingToDeduct = quantityNeeded;
        for (Batch batch : productBatches) {
            if (batch.isOutOfStock() || batch.isExpired()) continue;

            int deducted = batch.deduct(remainingToDeduct);
            remainingToDeduct -= deducted;

            if (remainingToDeduct <= 0) break;
        }

        cleanupEmptyBatches();
        return true;
    }
    // TÍnh lượng tồn kho
    public int getTotalStock() {
        int total = 0;
        for (Batch batch : productBatches) {
            if (!batch.isExpired()) total += batch.getCurrentQty();
        }
        return total;
    }

    private void cleanupEmptyBatches() {
        productBatches.removeIf(Batch::isOutOfStock);
    }

    public List<Batch> getBatches() { return productBatches; }
}

