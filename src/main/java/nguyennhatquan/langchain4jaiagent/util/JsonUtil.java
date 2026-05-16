package nguyennhatquan.langchain4jaiagent.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.experimental.UtilityClass;
import nguyennhatquan.langchain4jaiagent.dto.ToolResponse;

@UtilityClass
public class JsonUtil {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            return "{}";
        }
    }

    public static <T> String success(T data, String message) {
        ToolResponse<T> response = ToolResponse.ok(data, message);
        return toJson(response);
    }

    public static String error(String message) {
        ToolResponse<?> response = ToolResponse.error(message);
        return toJson(response);
    }

    public static String successWithMessage(String data, String message) {
        ToolResponse<String> response = ToolResponse.ok(data, message);
        return toJson(response);
    }

    public static String successMessage(String message) {
        ToolResponse<Void> response = ToolResponse.ok(null, message);
        return toJson(response);
    }
}

