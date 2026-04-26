package nguyennhatquan.langchain4jaiagent.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;

public interface Assistant {
    @SystemMessage("Bạn là trợ lý tư vấn sản phẩm chuyên nghiệp. Hãy sử dụng công cụ tra cứu tồn kho và tài liệu chính sách để trả lời.")
    TokenStream chat(String message);
}