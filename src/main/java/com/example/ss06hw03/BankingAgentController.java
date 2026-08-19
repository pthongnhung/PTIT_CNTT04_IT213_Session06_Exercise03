package com.example.ss06hw03;

import java.time.Instant;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/agent")
public class BankingAgentController {

    private static final String SYSTEM_PROMPT = """
            Bạn là trợ lý ngân hàng. Khi người dùng yêu cầu chuyển tiền và đã cung cấp đủ
            tài khoản nguồn, tài khoản nhận, ngân hàng nhận, số tiền, loại tiền và nội dung,
            bắt buộc gọi tool bank_transfer. Không tự bịa kết quả giao dịch. Sau khi tool chạy,
            trả lời ngắn gọn bằng tiếng Việt dựa đúng trên kết quả của tool.
            """;

    private final ChatClient chatClient;
    private final ToolCallback bankTransferTool;

    public BankingAgentController(
            ChatClient.Builder chatClientBuilder,
            @Qualifier("bankTransferTool") ToolCallback bankTransferTool) {
        this.chatClient = chatClientBuilder.build();
        this.bankTransferTool = bankTransferTool;
    }

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<String>> chat(@RequestParam String prompt) {
        if (!StringUtils.hasText(prompt)) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Tham số prompt không được để trống"));
        }

        String answer = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(prompt.trim())
                .options(OpenAiChatOptions.builder()
                        .toolCallbacks(bankTransferTool))
                .call()
                .content();

        return ResponseEntity.ok(ApiResponse.success("Xử lý yêu cầu thành công", answer));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Không thể xử lý yêu cầu: " + exception.getMessage()));
    }

    public record ApiResponse<T>(
            boolean success,
            String message,
            T data,
            Instant timestamp) {

        public static <T> ApiResponse<T> success(String message, T data) {
            return new ApiResponse<>(true, message, data, Instant.now());
        }

        public static <T> ApiResponse<T> error(String message) {
            return new ApiResponse<>(false, message, null, Instant.now());
        }
    }
}
