package honeyjoy.model.products;

import honeyjoy.model.enums.ProductType;

public class Service extends Product {
    public Service(String id, String name, double price) {
        super(id, name, price, ProductType.OTHER);
    }

    @Override
    public String getUnit() {
        return "Lần/Vé";
    }
}
// Class này nếu rảnh phát triển sau, chưa cần dùng đâu