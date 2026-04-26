package nguyennhatquan.langchain4jaiagent.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

@Component
public class ProductTools {
    @Tool("Kiểm tra tồn kho thực tế của sản phẩm qua mã SKU")
    public String checkStock(@P("Mã SKU sản phẩm, ví dụ: SKU-100") String sku) {
        return "Sản phẩm " + sku + " hiện còn 50 chiếc trong kho chi nhánh.";
    }
}