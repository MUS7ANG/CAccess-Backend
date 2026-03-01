package kg.nurtelekom.qacloud.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Обертка для постраничных результатов")
public record PageResponse<T>(
        @Schema(description = "Список элементов на текущей странице")
        List<T> content,
        @Schema(description = "Общее количество элементов", example = "100")
        long totalElements,
        @Schema(description = "Общее количество страниц", example = "10")
        int totalPages) {
}

