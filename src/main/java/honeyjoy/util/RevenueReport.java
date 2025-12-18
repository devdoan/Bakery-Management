package honeyjoy.util;

import java.util.HashMap;
import java.util.Map;

public class RevenueReport {
    public double totalRevenue = 0;
    public int totalOrders = 0;
    // Map lưu: Tên sản phẩm -> [Số lượng bán, Tổng tiền]
    public Map<String, double[]> productDetails = new HashMap<>();

    public void addProductSales(String productName, int quantity, double total) {
        productDetails.putIfAbsent(productName, new double[]{0, 0});
        double[] current = productDetails.get(productName);
        current[0] += quantity; // Cộng dồn số lượng
        current[1] += total;    // Cộng dồn tiền
    }
}