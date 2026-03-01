package kg.nurtelekom.qacloud.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
@Schema(description = "Ответ с информацией о загруженном файле")
public record StoredFileUploadResponse(
        @Schema(description = "ID файла", example = "1")
        Long id,
        @Schema(description = "ID клиента-владельца", example = "1")
        Long clientId,
        @Schema(description = "Оригинальное имя файла", example = "document.pdf")
        String originalFilename,
        @Schema(description = "MIME-тип файла", example = "application/pdf")
        String contentType,
        @Schema(description = "Размер файла в байтах", example = "1024000")
        Long size,
        @Schema(description = "Путь к файлу на сервере", example = "/storage/client1/documents/document.pdf")
        String path,
        @Schema(description = "Ссылка для скачивания файла", example = "/api/v1/files/download/1")
        String downloadUrl,

        @JsonFormat(pattern = "dd.MM.yyyy HH:mm:ss")
        @Schema(description = "Дата и время загрузки", example = "18.01.2024 12:00:00")
        LocalDateTime uploadedAt
) {
}

