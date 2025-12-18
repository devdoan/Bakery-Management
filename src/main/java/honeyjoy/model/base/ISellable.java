package honeyjoy.model.base;

// Interface này được tạo ra nhằm mục đích định nghĩa hành vi chung của những thứ có thể buôn bán được trong cửa hàng và hoàn toàn có thể nằm trên hóa đơn
public interface ISellable {
    String getName(); // Tên sản phẩm, dịch vụ hiện trên hóa đơn
    double getSellPrice(); // Giá bán cho sản phẩm dịch vụ đó
    String getUnit(); //Đơn vị tính (cái, lần, giờ,...)

}
