package honeyjoy.model.products;

import honeyjoy.model.enums.ProductType;

public class Cake extends TangibleProduct{
    private String flavor; //Vị của bánh (Matcha, Chôclate, banana, ...)
    private String size;

    public Cake(String id, String name, double basePrice, String flavor, String size) {
        // Từ khoá super: Gọi constructor của lớp cha (Product)
        super(id, name, basePrice, ProductType.CAKE);
        this.flavor = flavor;
        this.size = size;
    }

    // Override các phương thức của cha
    // phương thức cần định nghĩa lại
    @Override
    public String getUnit() {
        return "Cái";
    }

    //Getters
    public String getFlavor() {
        return flavor;
    }

    public String getSize() {
        return size;
    }

    @Override
    public String toString() {
        return name + " (" + flavor + " - " + size + ")";
    }

}
