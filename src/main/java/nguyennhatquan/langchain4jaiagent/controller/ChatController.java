package nguyennhatquan.langchain4jaiagent.controller;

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
        StringBuilder buffer = new StringBuilder();

        try {
            assistant.chat(message)
                    .onPartialResponse(token -> {
                        try {
                            String formattedToken = formatToken(token, buffer);
                            if (!formattedToken.isEmpty()) {
                                emitter.send(formattedToken);
                            }
                        } catch (java.io.IOException e) {
                            emitter.completeWithError(e);
                        }
                    })
                    .onCompleteResponse(res -> {
                        try {
                            // Gửi phần còn lại trong buffer
                            if (!buffer.isEmpty()) {
                                emitter.send(buffer.toString());
                            }
                            emitter.complete();
                        } catch (java.io.IOException e) {
                            emitter.completeWithError(e);
                        }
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

    private String formatToken(String token, StringBuilder buffer) {
        buffer.append(token);
        String result = "";

        // Xử lý dấu chấm + khoảng trắng + chữ hoa
        if (buffer.toString().matches(".*\\.\\s+[A-ZĐ].*")) {
            int lastDotIndex = buffer.lastIndexOf(".");
            if (lastDotIndex != -1 && lastDotIndex + 2 < buffer.length()) {
                result = buffer.substring(0, lastDotIndex + 2) + "\n";
                buffer.delete(0, lastDotIndex + 2);
            }
        }
        // Xử lý dấu hỏi + khoảng trắng
        else if (buffer.toString().matches(".*\\?\\s.*")) {
            int qIndex = buffer.lastIndexOf("?");
            if (qIndex != -1 && qIndex + 1 < buffer.length()) {
                result = buffer.substring(0, qIndex + 1) + "\n";
                buffer.delete(0, qIndex + 1);
            }
        }
        // Xử lý dấu chấm than + khoảng trắng
        else if (buffer.toString().matches(".*!\\s.*")) {
            int eIndex = buffer.lastIndexOf("!");
            if (eIndex != -1 && eIndex + 1 < buffer.length()) {
                result = buffer.substring(0, eIndex + 1) + "\n";
                buffer.delete(0, eIndex + 1);
            }
        }

        return result;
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
