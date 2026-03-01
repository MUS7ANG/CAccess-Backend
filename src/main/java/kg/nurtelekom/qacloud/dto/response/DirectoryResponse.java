package kg.nurtelekom.qacloud.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
@Schema(description = "Ответ с информацией о директории")
public record DirectoryResponse(
        @Schema(description = "ID директории", example = "1")
        Long id,

        @Schema(description = "ID клиента-владельца", example = "1")
        Long clientId,

        @Schema(description = "Название директории", example = "documents")
        String name,

        @JsonFormat(pattern = "dd.MM.yyyy HH:mm:ss")
        @Schema(description = "Дата и время создания", example = "18.01.2024 12:00:00")
        LocalDateTime createdAt) {
}
