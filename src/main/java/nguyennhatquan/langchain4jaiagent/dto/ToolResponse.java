package nguyennhatquan.langchain4jaiagent.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ToolResponse<T> {
    private boolean success;
    private String message;
    private T data;
    public static <T> ToolResponse<T> ok(T data, String message) {
        return new ToolResponse<>(true, message, data);
    }
    public static <T> ToolResponse<T> error(String message) {
        return new ToolResponse<>(false, message, null);
    }
}

