package nguyennhatquan.langchain4jaiagent.service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IngestionService {
    private final EmbeddingStore<TextSegment> store;

    @PostConstruct
    public void ingest() {
        List<Document> policies = List.of(
                Document.from("Chính sách đổi trả: Khách hàng được trả hàng trong 7 ngày nếu nguyên tem."),
                Document.from("Chính sách giao hàng: Miễn phí vận chuyển cho đơn hàng trên 1 triệu VNĐ.")
        );

        EmbeddingStoreIngestor.builder()
                .embeddingModel(new AllMiniLmL6V2EmbeddingModel())
                .embeddingStore(store)
                .build()
                .ingest(policies);
    }
}