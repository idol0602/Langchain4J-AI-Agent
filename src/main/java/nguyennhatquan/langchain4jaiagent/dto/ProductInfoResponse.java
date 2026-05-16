package nguyennhatquan.langchain4jaiagent.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductInfoResponse {
    private Long id;
    private String sku;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private Boolean isActive;
    public static ProductInfoResponse fromEntity(Object product) {
        try {
            return ProductInfoResponse.builder()
                    .id(getFieldValue(product, "id", Long.class))
                    .sku(getFieldValue(product, "sku", String.class))
                    .name(getFieldValue(product, "name", String.class))
                    .description(getFieldValue(product, "description", String.class))
                    .price(getFieldValue(product, "price", BigDecimal.class))
                    .stock(getFieldValue(product, "stock", Integer.class))
                    .isActive(getFieldValue(product, "isActive", Boolean.class))
                    .build();
        } catch (Exception e) {
            return null;
        }
    }

    private static <T> T getFieldValue(Object obj, String fieldName, Class<T> type) {
        try {
            var field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return (T) field.get(obj);
        } catch (Exception e) {
            return null;
        }
    }
}

