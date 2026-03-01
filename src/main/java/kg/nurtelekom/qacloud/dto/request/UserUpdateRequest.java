package kg.nurtelekom.qacloud.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import kg.nurtelekom.qacloud.enums.Role;
import kg.nurtelekom.qacloud.enums.UserStatus;

public record UserUpdateRequest(
        @Schema(example = "admin_user_updated", description = "Новое имя пользователя")
        @Size(min = 3, max = 50, message = "Имя пользователя должно быть от 3 до 50 символов")
        @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Имя пользователя может содержать только буквы, цифры, _ и -")
        String username,

        @Schema(example = "NewPassword123!", description = "Новый пароль пользователя")
        @Size(min = 8, max = 64, message = "Пароль должен быть от 8 до 64 символов")
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).*$", message = "Пароль должен содержать как минимум одну заглавную букву и одну цифру")
        String password,

        @Schema(example = "ADMIN", description = "Новая роль пользователя")
        Role role,

        @Schema(example = "ACTIVE", description = "Новый статус пользователя")
        UserStatus status,

        @Schema(example = "2", description = "Новый ID клиента")
        Long clientId
) {
}