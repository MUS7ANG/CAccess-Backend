package kg.nurtelekom.qacloud.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
@Schema(description = "Информация о логе доступа клиента")
public record AccessLogResponse(
        @Schema(description = "ID лога", example = "1")
        Long id,
        
        @Schema(description = "ID клиента", example = "1")
        Long clientId,
        
        @Schema(description = "ID пользователя", example = "1")
        Long userId,
        
        @Schema(description = "Имя пользователя", example = "admin")
        String username,
        
        @Schema(description = "Выполненное действие", example = "UPLOAD_FILE")
        String action,
        
        @Schema(description = "Ресурс, с которым работали", example = "document.pdf")
        String resource,
        
        @Schema(description = "IP адрес клиента", example = "192.168.1.1")
        String ipAddress,
        
        @Schema(description = "Успешность операции", example = "true")
        boolean success,
        
        @Schema(description = "Сообщение о результате", example = "File uploaded successfully")
        String message,
        
        @Schema(description = "User Agent браузера", example = "Mozilla/5.0...")
        String userAgent,
        
        @JsonFormat(pattern = "dd.MM.yyyy HH:mm:ss")
        @Schema(description = "Дата и время выполнения действия", example = "18.01.2024 12:00:00")
        LocalDateTime createdAt
) {
}