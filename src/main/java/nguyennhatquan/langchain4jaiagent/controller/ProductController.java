package nguyennhatquan.langchain4jaiagent.controller;

import lombok.RequiredArgsConstructor;
import nguyennhatquan.langchain4jaiagent.service.ProductService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;
}
