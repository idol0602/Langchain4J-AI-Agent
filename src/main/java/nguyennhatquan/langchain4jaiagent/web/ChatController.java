package nguyennhatquan.langchain4jaiagent.web;

import lombok.RequiredArgsConstructor;
import nguyennhatquan.langchain4jaiagent.service.Assistant;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class ChatController {
    private final Assistant assistant;

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestParam String message) {
        SseEmitter emitter = new SseEmitter(180_000L);

        try {
            assistant.chat(message)
                    .onPartialResponse(token -> {
                        try {
                            emitter.send(token);
                        } catch (java.io.IOException e) {
                            emitter.completeWithError(e);
                        }
                    })
                    .onCompleteResponse(res -> {
                        emitter.complete();
                    })
                    .onError(error -> {
                        try {
                            String errorMsg = buildErrorMessage(error);
                            emitter.send(SseEmitter.event()
                                    .name("error")
                                    .data(errorMsg)
                                    .build());
                            emitter.completeWithError(error);
                        } catch (java.io.IOException e) {
                            // Ignore - connection already closed
                        }
                    })
                    .start();
        } catch (Exception e) {
            try {
                String errorMsg = buildErrorMessage(e);
                emitter.send(SseEmitter.event()
                        .name("error")
                        .data(errorMsg)
                        .build());
                emitter.completeWithError(e);
            } catch (java.io.IOException ex) {
                // Ignore - connection already closed
            }
        }

        return emitter;
    }

    private String buildErrorMessage(Throwable error) {
        String message = error.getMessage();
        if (message == null) {
            message = "Lỗi không xác định";
        }

        if (message.contains("more credits") || message.contains("402")) {
            return "❌ Tài khoản không đủ credit. Vui lòng nạp thêm credit tại OpenRouter.";
        }

        if (message.contains("timeout") || message.contains("408")) {
            return "⏱️ Yêu cầu hết thời gian chờ. Vui lòng thử lại.";
        }

        if (message.contains("rate limit") || message.contains("429")) {
            return "⚠️ Bạn đang gửi yêu cầu quá nhanh. Vui lòng chờ một lúc.";
        }

        return "❌ Lỗi: " + message;
    }
}
