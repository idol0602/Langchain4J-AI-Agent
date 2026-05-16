package nguyennhatquan.langchain4jaiagent.service;

import lombok.RequiredArgsConstructor;
import nguyennhatquan.langchain4jaiagent.entity.Product;
import nguyennhatquan.langchain4jaiagent.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {
    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<Product> getProductByIsActiveTrue() {
        return productRepository.getProductByIsActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<Product> searchProductByName(String name) {
        return productRepository.searchProductByName(name);
    }

    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.getProductById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public Product findBySku(String sku) {
        return productRepository.findBySku(sku).orElse(null);
    }

    @Transactional(readOnly = true)
    public Integer getStock(String sku) {
        Product product = findBySku(sku);
        return product != null ? product.getStock() : -1;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public boolean updateStock(String sku, Integer newStock) {
        try {
            // Validate input
            if (sku == null || sku.trim().isEmpty()) {
                return false;
            }

            if (newStock == null || newStock < 0) {
                return false;
            }

            Optional<Product> productOptional = productRepository.findBySku(sku);

            if (productOptional.isEmpty()) {
                logger.warn("❌ Không tìm thấy sản phẩm với SKU: {}", sku);
                return false;
            }

            Product product = productOptional.get();
            Integer oldStock = product.getStock();
            logger.info("✓ Found product: id={}, oldStock={}", product.getId(), oldStock);

            product.setStock(newStock);
            logger.debug("✓ Stock set to new value");

            Product saved = productRepository.save(product);
            logger.info("✓ Product saved to repository: id={}", saved.getId());


            logger.info("✅ SUCCESS: Stock updated - SKU: {}, {} → {}", sku, oldStock, newStock);
            logger.info("=== END updateStock (SUCCESS) ===");
            return true;

        } catch (Exception e) {
            logger.error("❌ EXCEPTION in updateStock for SKU: {}", sku);
            logger.error("Exception type: {}", e.getClass().getName());
            logger.error("Exception message: {}", e.getMessage());
            logger.error("Stack trace:", e);
            logger.info("=== END updateStock (FAILED) ===");
            return false;
        }
    }

    @Transactional(readOnly = true)
    public Product getProductDetails(String sku) {
        return findBySku(sku);
    }
}

