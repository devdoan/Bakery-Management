package honeyjoy.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime; // <--- Import cái này

import honeyjoy.model.products.Product;

public class JsonFileHandler {

    // Đăng ký CẢ HAI Adapter
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())          // Xử lý ngày
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())  // Xử lý ngày + giờ (QUAN TRỌNG)
            .registerTypeAdapter(Product.class, new ProductAdapter())
            .create();

    // Lưu danh sách xuống file
    public static <T> void saveToFile(T data, String fileName) {
        try (Writer writer = new FileWriter(fileName)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Đọc danh sách từ file
    public static <T> T loadFromFile(String fileName, Type type) {
        File file = new File(fileName);
        if (!file.exists()) {
            return null;
        }
        try (Reader reader = new FileReader(file)) {
            return gson.fromJson(reader, type);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            // --- BẮT LỖI FILE HỎNG / SAI ĐỊNH DẠNG ---
            System.err.println("Lỗi khi đọc file " + fileName + ": " + e.getMessage());
            System.err.println("File có thể bị hỏng hoặc sai định dạng ngày tháng cũ. Hệ thống sẽ bỏ qua file này.");
            return null; // Trả về null để chương trình tự tạo list mới, không bị crash
        }
    }

    public static void ensureDataDirectoryExists() {
        java.io.File dir = new java.io.File("data");
        if (!dir.exists()) {
            dir.mkdirs(); // Tự tạo thư mục data nếu chưa có
        }
    }
}