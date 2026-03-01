package kg.nurtelekom.qacloud.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import kg.nurtelekom.qacloud.enums.Role;
import kg.nurtelekom.qacloud.enums.UserStatus;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record UserResponse(
        @Schema(example = "1", description = "ID пользователя")
        Long id,

        @Schema(example = "admin_user", description = "Имя пользователя")
        String username,

        @Schema(example = "ADMIN", description = "Роль пользователя")
        Role role,

        @Schema(example = "1", description = "ID клиента")
        Long clientId,

        @Schema(example = "ACTIVE", description = "Статус пользователя")
        UserStatus status,

        @Schema(description = "Дата создания")
        LocalDateTime createdAt,

        @Schema(description = "Дата последнего обновления")
        LocalDateTime updatedAt
) {
}