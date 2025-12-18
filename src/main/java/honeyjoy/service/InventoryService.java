package honeyjoy.service;

import com.google.gson.reflect.TypeToken;
import honeyjoy.model.inventory.Batch;
import honeyjoy.model.inventory.Ingredient;
import honeyjoy.model.products.Cake; // Ví dụ lưu Cake
import honeyjoy.model.products.Product;
import honeyjoy.model.products.TangibleProduct;
import honeyjoy.util.JsonFileHandler;
import honeyjoy.model.inventory.IngredientBatch;

import java.time.LocalDate;
import java.util.*;

public class InventoryService {
    // CẢI TIẾN 1: Dùng Map để tìm kiếm nguyên liệu cực nhanh (O(1))
    // Key: IngredientID, Value: Ingredient Object
    private Map<String, Ingredient> inventoryMap;
    private List<Product> productList; // Cần giữ list này để lưu file

    // Đường dẫn file
    private static final String INGREDIENT_FILE = "data/ingredients.json";
    private static final String CAKE_FILE = "data/cakes.json";
    //private static final String SERVICE_FILE = "data/services.json";

    public InventoryService() {
        this.inventoryMap = new HashMap<>();
        this.productList = new ArrayList<>();
        loadData(); // <--- Tự động load khi khởi tạo
    }

    public InventoryService(List<Ingredient> inventoryList) {
        // Chuyển List sang Map ngay khi khởi tạo Service
        this.inventoryMap = new HashMap<>();
        for (Ingredient ing : inventoryList) {
            this.inventoryMap.put(ing.getId(), ing);
        }
        // Cách viết gọn hơn bằng Java Stream nếu bạn thích:
        // this.inventoryMap = inventoryList.stream().collect(Collectors.toMap(Ingredient::getId, item -> item));
    }

    // =========================================================================
    // QUY TRÌNH 1: SẢN XUẤT (Production Flow)
    // Logic: Kiểm tra NL -> Trừ NL -> Tạo Bánh -> Nhập kho Bánh -> Lưu file
    // =========================================================================

    public boolean canMakeProduct(Product product, int quantity) {
        if (quantity <= 0) return false; // Validate số âm
        Map<String, Double> recipe = product.getRecipe();
        for (Map.Entry<String, Double> entry : recipe.entrySet()) {
            String ingId = entry.getKey();
            double required = entry.getValue() * quantity;
            Ingredient ing = inventoryMap.get(ingId);
            if (ing == null || ing.getTotalStock() < required) return false;
        }
        return true;
    }

    // Đổi tên hàm từ processProductOrder -> produceProduct cho rõ nghĩa
    public void produceProduct(Product product, int quantity, int shelfLifeDays) {
        // VALIDATION ĐẦU VÀO
        if (product == null) throw new IllegalArgumentException("Sản phẩm không tồn tại");
        if (quantity <= 0) throw new IllegalArgumentException("Số lượng sản xuất phải > 0");
        if (shelfLifeDays <= 0) throw new IllegalArgumentException("Hạn sử dụng phải > 0");

        if (product instanceof TangibleProduct) {
            TangibleProduct tangibleItem = (TangibleProduct) product;

            if (!canMakeProduct(product, quantity)) {
                throw new RuntimeException("Thiếu nguyên liệu!");
            }

            for (Map.Entry<String, Double> entry : product.getRecipe().entrySet()) {
                Ingredient ing = inventoryMap.get(entry.getKey());
                if (ing != null) ing.deductStock(entry.getValue() * quantity);
            }

            String batchCode = "BATCH-" + LocalDate.now() + "-" + UUID.randomUUID().toString().substring(0, 4);
            Batch newBatch = new Batch(batchCode, product.getId(), LocalDate.now(), shelfLifeDays, quantity);
            tangibleItem.addBatch(newBatch);

            System.out.println("Đã sản xuất: " + quantity + " " + product.getName());
            saveData();
        } else {
            System.out.println("Sản phẩm dịch vụ không cần sản xuất.");
        }
    }

    // =========================================================================
    // QUY TRÌNH 2: BÁN HÀNG (Sales Flow)
    // Logic: Kiểm tra kho Bánh -> Trừ kho Bánh -> Lưu file
    // =========================================================================

    public boolean checkStockForSale(Product product, int quantityToSell) {
        if (product instanceof TangibleProduct) {
            TangibleProduct tangible = (TangibleProduct) product;
            return tangible.getTotalStock() >= quantityToSell;
        }
        return true; // Service luôn bán được
    }

    public void deductProductStockForSale(Product product, int quantityToSell) {
        if (product instanceof TangibleProduct) {
            TangibleProduct tangible = (TangibleProduct) product;

            // 1. Kiểm tra tồn kho thành phẩm
            if (!checkStockForSale(product, quantityToSell)) {
                throw new RuntimeException("Hết hàng: " + product.getName());
            }

            // 2. Trừ kho thành phẩm (FIFO - Lô cũ trừ trước)
            tangible.deductStock(quantityToSell);

            // 3. Lưu trạng thái (Kho Bánh đã thay đổi)
            saveData();
        }
        // Nếu là Service thì không làm gì cả
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    // Hàm giả lập việc lưu dữ liệu xuống file
    private void saveData() {
        // 1. Save Ingredients
        List<Ingredient> ingredients = new ArrayList<>(inventoryMap.values());
        JsonFileHandler.saveToFile(ingredients, INGREDIENT_FILE);

        // 2. Save Products (Tách ra)
        List<Cake> cakes = new ArrayList<>();
        // List<Service> services = new ArrayList<>();

        for (Product p : productList) {
            if (p instanceof Cake) {
                cakes.add((Cake) p);
            }
            // else if (p instanceof Service) {
            //    services.add((Service) p);
            // }
        }
        JsonFileHandler.saveToFile(cakes, CAKE_FILE);
        // JsonFileHandler.saveToFile(services, SERVICE_FILE);
    }

    private void loadData() {
        // 1. Load Ingredients
        List<Ingredient> ingredients = JsonFileHandler.loadFromFile(INGREDIENT_FILE, new TypeToken<List<Ingredient>>(){}.getType());
        if(ingredients != null) {
            for (Ingredient ing : ingredients) {
                inventoryMap.put(ing.getId(), ing);
            }
        }

        // 2. Load Sản phẩm (Ví dụ load Cake)
        // Lưu ý: Với List<Product> đa hình, Gson cần cấu hình nâng cao.
        // Để đơn giản cho đồ án, bạn có thể lưu riêng List<Cake>
        List<Cake> cakes = JsonFileHandler.loadFromFile(CAKE_FILE, new TypeToken<List<Cake>>(){}.getType());
        if (cakes != null) productList.addAll(cakes);

        // 3. Load Services (Nếu bạn đã tạo class Service)
        // List<Service> services = JsonFileHandler.loadFromFile(SERVICE_FILE, new TypeToken<List<Service>>(){}.getType());
        // if (services != null) productList.addAll(services);
    }

    // ------------------------------------------------------------------
    // 1. NGHIỆP VỤ MANAGER: NHẬP KHO NGUYÊN LIỆU (TÍNH GIÁ VỐN)
    // ------------------------------------------------------------------
    public void importIngredient(String ingId, double amount, int shelfLifeDays, double totalBatchCost) {

        if (amount <= 0) throw new IllegalArgumentException("Số lượng nhập phải > 0");
        if (totalBatchCost < 0) throw new IllegalArgumentException("Giá nhập không được âm");

        Ingredient ing = inventoryMap.get(ingId);
        if (ing == null) {
            throw new RuntimeException("Nguyên liệu " + ingId + " chưa có trong hệ thống!");
        }

        // Tạo mã lô tự động (VD: IMP-20231217-X890)
        String batchCode = "IMP-" + LocalDate.now() + "-" + UUID.randomUUID().toString().substring(0,4);

        // Gọi hàm nhập kho mới
        ing.importStock(batchCode, amount, shelfLifeDays, totalBatchCost);

        System.out.println("Manager đã nhập: " + ing.getName());
        System.out.println("  - Số lượng: " + amount + " " + ing.getUnit());
        System.out.println("  - Tổng chi phí: " + totalBatchCost + " VNĐ");

        // Lưu dữ liệu
        saveData();
    }

    // ------------------------------------------------------------------
    // 2. NGHIỆP VỤ MANAGER: CAN THIỆP XÓA LÔ (Khi nhập sai hoặc hàng hỏng)
    // ------------------------------------------------------------------

    // Xóa lô nguyên liệu
    public void removeIngredientBatch(String ingId, String batchCode) {
        Ingredient ing = inventoryMap.get(ingId);
        if (ing != null) {
            boolean removed = ing.removeBatch(batchCode);
            if (removed) {
                System.out.println("Đã xóa lô nguyên liệu: " + batchCode);
                saveData();
            } else {
                System.out.println("Không tìm thấy lô " + batchCode + " để xóa.");
            }
        }
    }

    // Xóa lô thành phẩm (Bánh)
    public void removeProductBatch(String productId, String batchCode) {
        Product p = getProductById(productId);
        if (p instanceof TangibleProduct) {
            TangibleProduct tp = (TangibleProduct) p;

            // Bạn cần thêm hàm removeBatch vào TangibleProduct tương tự như Ingredient nhé
            // boolean removed = tp.removeBatch(batchCode);

            // Tạm thời dùng code xử lý trực tiếp list (nếu lười sửa TangibleProduct):
            boolean removed = tp.getBatches().removeIf(b -> b.getBatchCode().equals(batchCode));

            if (removed) {
                System.out.println("Đã xóa lô bánh: " + batchCode);
                saveData();
            }
        }
    }

    // Hàm đăng ký sản phẩm vào quản lý (Gọi khi khởi tạo app)
    public void registerProduct(Product p) {
        this.productList.add(p);
    }

    public Product getProductById(String id) {
        return productList.stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null);
    }

    // Getter này dùng để hiển thị lên bảng quản lý kho nếu cần
    public Ingredient getIngredientById(String id) {
        return inventoryMap.get(id);
    }

    // --- HÀM NÀY ĐỂ HỖ TRỢ SALES VIEW ---
    public List<Product> getAllProducts() {
        // Trả về bản sao của danh sách để tránh lỗi khi đang duyệt
        return new ArrayList<>(this.productList);
    }

    // --- BỔ SUNG CHO PRODUCT MANAGEMENT ---

    // Lấy danh sách nguyên liệu để chọn khi tạo công thức bánh
    public List<Ingredient> getAllIngredients() {
        return new ArrayList<>(inventoryMap.values());
    }

    // Hàm cập nhật bánh (Lưu công thức mới, giá mới...)
    public void updateProduct(Product product) {
        saveData(); // Chỉ cần lưu lại file JSON là xong
    }

    // Hàm xóa bánh (Ngừng kinh doanh)
    public void deleteProduct(String productId) {
        productList.removeIf(p -> p.getId().equals(productId));
        saveData();
    }

    // Hàm thêm mới (Wrapper)
    public void addNewProduct(Product p) {
        registerProduct(p);
        saveData();
    }

    // --- [BỔ SUNG] QUẢN LÝ NGUYÊN LIỆU ---

    // 1. Thêm mới nguyên liệu (Chỉ định nghĩa, chưa có tồn kho)
    public void addNewIngredient(Ingredient ing) {
        inventoryMap.put(ing.getId(), ing);
        saveData();
    }

    // 2. Xóa nguyên liệu
    public void deleteIngredient(String id) {
        inventoryMap.remove(id);
        saveData();
    }

    // 3. Cập nhật thông tin (Tên, Đơn vị...)
    public void updateIngredient(Ingredient ing) {
        // Vì ing là tham chiếu (reference) trong Map, nên sửa field của nó là Map tự cập nhật.
        // Ta chỉ cần gọi save để ghi xuống file.
        saveData();
    }

    // --- ĐIỀU CHỈNH SỐ LƯỢNG TRỰC TIẾP TRÊN LÔ ---
    public void adjustBatchQuantity(String ingId, String batchCode, double amount) {
        Ingredient ing = inventoryMap.get(ingId);
        if (ing != null) {
            // Tìm đúng cái lô có mã batchCode
            for (IngredientBatch batch : ing.getBatches()) {
                if (batch.getBatchCode().equals(batchCode)) {
                    batch.adjustQuantity(amount); // Gọi hàm vừa thêm ở Bước 1
                    saveData(); // Lưu lại ngay
                    System.out.println("Đã điều chỉnh lô " + batchCode + ": " + (amount > 0 ? "+" : "") + amount);
                    return;
                }
            }
        }
    }

    // --- CẬP NHẬT HẠN SỬ DỤNG CHO LÔ ---
    public void updateBatchExpiry(String ingId, String batchCode, LocalDate newDate) {
        Ingredient ing = inventoryMap.get(ingId);
        if (ing != null) {
            for (IngredientBatch batch : ing.getBatches()) {
                if (batch.getBatchCode().equals(batchCode)) {
                    batch.setExpDate(newDate); // Gọi hàm setter vừa tạo ở bước 1
                    saveData(); // Lưu ngay xuống file
                    System.out.println("Đã cập nhật HSD lô " + batchCode + " thành: " + newDate);
                    return;
                }
            }
        }
    }

    // --- [MỚI] QUẢN LÝ LÔ BÁNH (Product Batch) ---

    // 1. Điều chỉnh số lượng lô bánh
    public void adjustProductBatchQuantity(String productId, String batchCode, int amount) {
        Product p = getProductById(productId);
        if (p instanceof TangibleProduct) {
            TangibleProduct tp = (TangibleProduct) p;
            for (Batch b : tp.getBatches()) {
                if (b.getBatchCode().equals(batchCode)) {
                    b.adjustQuantity(amount);
                    saveData();
                    return;
                }
            }
        }
    }

    // 2. Cập nhật hạn sử dụng lô bánh
    public void updateProductBatchExpiry(String productId, String batchCode, LocalDate newDate) {
        Product p = getProductById(productId);
        if (p instanceof TangibleProduct) {
            TangibleProduct tp = (TangibleProduct) p;
            for (Batch b : tp.getBatches()) {
                if (b.getBatchCode().equals(batchCode)) {
                    b.setExpDate(newDate);
                    saveData();
                    return;
                }
            }
        }
    }

}