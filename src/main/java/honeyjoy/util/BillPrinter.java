package honeyjoy.util;

import honeyjoy.model.order.InStoreOrder;
import honeyjoy.model.order.OrderDetail;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

public class BillPrinter {

    private static final String SEPARATOR = "------------------------------------------------\n";
    private static final String DASH_LINE = "- - - - - - - - - - - - - - - - - - - - - - - - \n";

    public static void exportBill(InStoreOrder order, String sellerName) {
        // Tạo thư mục bills nếu chưa có
        File dir = new File("data/bills");
        if (!dir.exists()) dir.mkdirs();

        String fileName = "data/bills/" + order.getOrderId() + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();

            // HEADER (Cửa hàng)
            sb.append("\n");
            centerText(sb, "HONEYJOY BAKERY & COFFEE");
            centerText(sb, "279 Đ. Nguyễn Tri Phương, Phường Diên Hồng, HCM");
            centerText(sb, "Hotline: 0866 966 834");
            sb.append(SEPARATOR);

            // THÔNG TIN CHUNG
            sb.append(String.format("Ngày: %-25s\n", order.getOrderDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
            sb.append(String.format("Thu ngân: %-25s\n", sellerName));
            sb.append(String.format("Mã Đơn: %-25s\n", order.getOrderId()));
            sb.append(DASH_LINE);

            // THÔNG TIN KHÁCH HÀNG
            sb.append(String.format("Khách hàng: %s\n", order.getCustomerName()));
            sb.append(String.format("SĐT:        %s\n", order.getCustomerPhone()));
            sb.append(SEPARATOR);

            // DANH SÁCH SẢN PHẨM (Format dạng bảng)
            // Cột: Tên (20) | SL (4) | Đơn Giá (10) | Thành Tiền (12)
            sb.append(String.format("%-18s %4s %10s %12s\n", "Tên món", "SL", "Đơn Giá", "T.Tiền"));
            sb.append(DASH_LINE);

            for (OrderDetail item : order.getItems()) {
                String name = item.getProduct().getName();
                // Nếu tên dài quá 18 ký tự thì cắt bớt cho đẹp
                if (name.length() > 18) name = name.substring(0, 15) + "...";

                sb.append(String.format("%-18s %4d %10s %12s\n",
                        name,
                        item.getQuantity(),
                        formatMoney(item.getProduct().getSellPrice()),
                        formatMoney(item.getLineTotal())
                ));
            }
            sb.append(SEPARATOR);

            // TỔNG KẾT
            sb.append(String.format("%-34s %12s\n", "Tổng tiền hàng:", formatMoney(order.getFinalTotal())));
            sb.append(String.format("%-34s %12s\n", "Chiết khấu:", "0"));
            sb.append(DASH_LINE);

            // Dòng TỔNG THANH TOÁN to bự
            sb.append(String.format("%-25s %21s\n", "THANH TOÁN:", formatMoney(order.getFinalTotal()) + " VND"));
            sb.append("\n");

            // 6. QR CODE (ASCII ART)
            centerText(sb, "QUÉT MÃ ĐỂ TÍCH ĐIỂM / TRA CỨU");
            drawAsciiQRCode(sb, order.getOrderId());

            // 7. FOOTER
            sb.append("\n");
            centerText(sb, "Cảm ơn quý khách và hẹn gặp lại!");
            centerText(sb, "Pass wifi: honeyjoy888");
            sb.append("\n\n");

            // Ghi xuống file
            writer.write(sb.toString());
            System.out.println("Đã in hóa đơn ra file: " + fileName);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Hàm hỗ trợ căn giữa văn bản
    private static void centerText(StringBuilder sb, String text) {
        int width = 48; // Độ rộng giả định của tờ hóa đơn
        int padding = (width - text.length()) / 2;
        for (int i = 0; i < padding; i++) sb.append(" ");
        sb.append(text).append("\n");
    }

    // Hàm định dạng tiền tệ (10000 -> 10,000)
    private static String formatMoney(double amount) {
        return String.format("%,.0f", amount);
    }

    // Hàm vẽ QR Code giả bằng ký tự
    // Xem xét sự khác biệt giữa txt trên intellij và Notepad, chứ thấy vẽ notepad hơi xấu rồi đấy :V
    private static void drawAsciiQRCode(StringBuilder sb, String data) {
        sb.append("      ██████████████████████████\n");
        sb.append("      ██                      ██\n");
        sb.append("      ██    SCAN ORDER ID     ██\n");
        // Căn giữa mã đơn trong khung QR
        int padding = (22 - data.length()) / 2;
        sb.append("      ██");
        for(int i=0; i<padding; i++) sb.append(" ");
        sb.append(data);
        for(int i=0; i < (22 - data.length() - padding); i++) sb.append(" ");
        sb.append("██\n");

        sb.append("      ██                      ██\n");
        sb.append("      ██████████████████████████\n");
    }
}