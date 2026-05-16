package nguyennhatquan.langchain4jaiagent.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import nguyennhatquan.langchain4jaiagent.entity.Product;
import nguyennhatquan.langchain4jaiagent.service.ProductService;
import nguyennhatquan.langchain4jaiagent.dto.ProductInfoResponse;
import nguyennhatquan.langchain4jaiagent.util.JsonUtil;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductTools {
    private final ProductService productService;

    @Tool("Kiểm tra tồn kho thực tế của sản phẩm qua mã SKU")
    public String checkStock(@P("Mã SKU sản phẩm, ví dụ: SKU-100") String sku) {
        Integer stock = productService.getStock(sku);

        if (stock == -1) {
            return JsonUtil.error("Không tìm thấy sản phẩm với SKU: " + sku);
        }

        return JsonUtil.success(stock, "Kiểm tra tồn kho thành công. Sản phẩm " + sku + " còn " + stock + " chiếc");
    }

    @Tool("Lấy chi tiết thông tin sản phẩm bao gồm tên, mô tả, giá và tồn kho")
    public String getProductInfo(@P("Mã SKU sản phẩm") String sku) {
        Product product = productService.getProductDetails(sku);

        if (product == null) {
            return JsonUtil.error("Không tìm thấy sản phẩm với SKU: " + sku);
        }

        ProductInfoResponse productInfo = ProductInfoResponse.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .isActive(product.getIsActive())
                .build();

        return JsonUtil.success(productInfo, "Lấy thông tin sản phẩm thành công");
    }

    @Tool("Cập nhật số lượng tồn kho cho sản phẩm")
    public String updateProductStock(@P("Mã SKU sản phẩm") String sku,
                                      @P("Số lượng mới") Integer newStock) {
        try {
            // Validate inputs
            if (sku == null || sku.trim().isEmpty()) {
                return JsonUtil.error("Mã SKU không hợp lệ. Vui lòng kiểm tra lại.");
            }

            if (newStock == null || newStock < 0) {
                return JsonUtil.error("Số lượng tồn kho phải là số không âm. Giá trị: " + newStock);
            }

            // Try to update stock
            boolean success = productService.updateStock(sku, newStock);

            if (!success) {
                return JsonUtil.error("Cập nhật thất bại. Không tìm thấy sản phẩm với SKU: " + sku);
            }

            return JsonUtil.success(
                    newStock,
                    "Cập nhật tồn kho thành công. SKU: " + sku + " - Số lượng mới: " + newStock + " chiếc"
            );

        } catch (Exception e) {
            return JsonUtil.error("Lỗi kỹ thuật khi cập nhật tồn kho: " + e.getMessage());
        }
    }

    @Tool("Lấy thông tin của tất cả sản phẩm")
    public String getAllProduct() {
        List<Product> list = productService.getProductByIsActiveTrue();

        if(list.isEmpty()) {
            return JsonUtil.success(list, "Danh sách sản phẩm rỗng");
        }

        List<ProductInfoResponse> productInfoList = list.stream()
                .map(product -> ProductInfoResponse.builder()
                        .id(product.getId())
                        .sku(product.getSku())
                        .name(product.getName())
                        .description(product.getDescription())
                        .price(product.getPrice())
                        .stock(product.getStock())
                        .isActive(product.getIsActive())
                        .build()
                )
                .toList();

        return JsonUtil.success(productInfoList, "Lấy ra danh sách sản phẩm thành công");
    }
}