package honeyjoy.model.products;

import honeyjoy.model.base.ISellable;
import honeyjoy.model.enums.ProductType;
import java.util.HashMap;
import java.util.Map;

// Product implement ISellable -> Đây là các thứ bán được nhưng khác với vé hoặc phí ship, đây là các sản phẩn vật lí cụ thể
public abstract class Product implements ISellable {
    protected String id;
    protected String name;
    protected double basePrice;
    protected double sellPrice;
    protected ProductType type;
    protected Map<String, Double> recipe = new HashMap<>();

    // Constructor: Chỉ cần basePrice khi tạo sản phẩm
    // sellPrice sẽ được tính toán sau dựa trên đơn hàng (có giảm giá hay không)
    public Product(String id, String name, double basePrice, ProductType type) {
        this.id = id;
        this.name = name;
        this.basePrice = basePrice;
        this.sellPrice = basePrice; // Mặc định = giá gốc, sẽ được cập nhật khi xử lý đơn
        this.type = type; // <--- Gán Enum
    }

    // Override các phương thức của ISellable
    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public double getSellPrice(){
        return this.sellPrice;
    }

    // getUnit() nên để lớp con Cake định nghĩa lại sau
    @Override
    public abstract String getUnit();

    // Phương thức cập nhật giá bán (dùng khi xử lý đơn hàng)
    public void setSellPrice(double sellPrice) {
        this.sellPrice = sellPrice;
    }

    // Phương thức áp dụng giảm giá (%)
    public void applyDiscount(double discountPercent) {
        if (discountPercent >= 0 && discountPercent <= 100) {
            this.sellPrice = this.basePrice * (1 - discountPercent / 100);
        }
    }

    // Phương thức reset giá bán về giá gốc
    public void resetSellPrice() {
        this.sellPrice = this.basePrice;
    }

    // Phương thức thêm nguyên liệu vào trong công thức của sản phẩm
    public void addRecipeIngredient(String ingredient, double amount){
        recipe.put(ingredient, amount);
    }

    // Getters
    public String getId() {
        return id;
    }

    public Map<String, Double> getRecipe() {
        return recipe;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public ProductType getType() { return type; }

    // Setter
    public void setName(String name) {this.name = name;}
}
