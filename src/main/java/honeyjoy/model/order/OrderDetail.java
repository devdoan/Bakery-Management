package honeyjoy.model.order;

import honeyjoy.model.base.ISellable;
import honeyjoy.model.products.Product;

public class OrderDetail {
    private Product product;
    private int quantity;

    private String productId;
    private String productName;
    private double unitPrice; // Giá tại thời điểm bán

    public OrderDetail(ISellable product, int quantity) {
        this.productName = product.getName();
        this.quantity = quantity;
        this.unitPrice = product.getSellPrice();

        if (product instanceof honeyjoy.model.products.Product) {
            this.product = (honeyjoy.model.products.Product) product;
            this.productId = ((honeyjoy.model.products.Product) product).getId();
        }
    }
    /*
    public double getLineTotal() {
        return quantity * unitPrice;
    }    */

    public double getLineTotal() {
        if (product != null) {
            return product.getSellPrice() * quantity;
        }
        // Fallback nếu product null (dùng giá lưu cứng)
        return unitPrice * quantity;
    }

    // Getters
    //public String getProductName() { return productName; }
    public String getProductName() {
        return product != null ? product.getName() : "Unknown";
    }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public String getProductId() { return productId; }

    public Product getProduct() {return product;}

    // Setters
    public void setProduct(Product product) {
        this.product = product;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

}
