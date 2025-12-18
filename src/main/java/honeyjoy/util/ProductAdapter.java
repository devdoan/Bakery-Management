package honeyjoy.util;

import com.google.gson.*;
import honeyjoy.model.enums.ProductType; // Import Enum
import honeyjoy.model.products.Cake;
//import honeyjoy.model.products.Drink;
import honeyjoy.model.products.Product;

import java.lang.reflect.Type;

public class ProductAdapter implements JsonDeserializer<Product>, JsonSerializer<Product> {

    @Override
    public Product deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject();

        // Mặc định nếu không có type thì coi là CAKE (hỗ trợ dữ liệu cũ)
        if (!jsonObject.has("type")) {
            return context.deserialize(json, Cake.class);
        }

        try {
            // Lấy chuỗi từ JSON và chuyển thành Enum
            String typeStr = jsonObject.get("type").getAsString();
            ProductType type = ProductType.valueOf(typeStr);

            switch (type) {
                case CAKE:
                    return context.deserialize(json, Cake.class);
                case DRINK:
                    // Nếu có class Drink, nếu chưa thì tạm comment dòng này
                    //return context.deserialize(json, Drink.class);
                case OTHER:
                    return context.deserialize(json, honeyjoy.model.products.Service.class);
                default:
                    return context.deserialize(json, Cake.class);
            }
        } catch (IllegalArgumentException e) {
            // Trường hợp file JSON bị sửa bậy bạ, không khớp Enum
            throw new JsonParseException("Loại sản phẩm không hợp lệ: " + jsonObject.get("type").getAsString());
        }
    }

    @Override
    public JsonElement serialize(Product src, Type typeOfSrc, JsonSerializationContext context) {
        return context.serialize(src);
    }
}