package nguyennhatquan.langchain4jaiagent.config;

import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import nguyennhatquan.langchain4jaiagent.service.Assistant;
import nguyennhatquan.langchain4jaiagent.tools.ProductTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;

@Configuration
public class AiConfig {

    private static final Logger logger = LoggerFactory.getLogger(AiConfig.class);

    @Bean
    public StreamingChatModel model(@Value("${langchain4j.open-ai.streaming-chat-model.api-key:}") String apiKey,
                                    @Value("${langchain4j.ai.baseUrl}") String baseURL,
                                    @Value("${langchain4j.ai.model}") String model,
                                    @Value("${langchain4j.ai.maxtoken}") int maxToken
                                    ) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            String err = "Missing required environment variable OPENROUTER_API_KEY (mapped to langchain4j.open-ai.streaming-chat-model.api-key).\n" +
                    "Please set OPENROUTER_API_KEY in your environment or in a local .env file and restart the application.";
            logger.error(err);
            throw new IllegalStateException(err);
        }

        return OpenAiStreamingChatModel.builder()
                .baseUrl(baseURL)
                .apiKey(apiKey)
                .modelName(model)
                .maxTokens(maxToken)
                .customHeaders(Collections.singletonMap("HTTP-Referer", "http://localhost:8080"))
                .build();
    }

    @Bean
    public Assistant assistant(StreamingChatModel model,
                               EmbeddingStore<TextSegment> store,
                               ProductTools tools) {

        ContentRetriever retriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(store)
                .embeddingModel(new AllMiniLmL6V2EmbeddingModel())
                .maxResults(2)
                .build();

        return AiServices.builder(Assistant.class)
                .streamingChatModel(model)
                .contentRetriever(retriever)
                .tools(tools)
                .build();
    }
}
