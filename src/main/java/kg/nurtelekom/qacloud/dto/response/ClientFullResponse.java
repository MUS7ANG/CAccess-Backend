package kg.nurtelekom.qacloud.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import kg.nurtelekom.qacloud.enums.ClientStatus;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ClientFullResponse(
        @Schema(example = "1")
        Long id,

        @Schema(example = "billing-service", description = "Специальный ID клиента")
        String clientSystemId,

        @Schema(example = "Billing Service O!", description = "Наименование клиента")
        String name,

        @Schema(example = "C:\\\\Qa-cloud\\\\storage\\", description = "Путь к хранилищу клиента")
        String storagePath,

        @Schema(example = "abc123def456", description = "API ключ клиента")
        String apiKey,

        @Schema(example = "BLOCKED", description = "Текущий статус клиента")
        ClientStatus status,

        @JsonFormat(pattern = "dd.MM.yyyy HH:mm:ss")
        LocalDateTime createdAt,

        @JsonFormat(pattern = "dd.MM.yyyy HH:mm:ss")
        @JsonInclude(JsonInclude.Include.NON_NULL)
        LocalDateTime updatedAt,

        @JsonFormat(pattern = "dd.MM.yyyy HH:mm:ss")
        @JsonInclude(JsonInclude.Include.NON_NULL)
        LocalDateTime deletedAt
) {
}
