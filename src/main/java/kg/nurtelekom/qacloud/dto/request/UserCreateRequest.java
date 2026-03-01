package kg.nurtelekom.qacloud.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import kg.nurtelekom.qacloud.enums.Role;

public record UserCreateRequest(
        @Schema(example = "admin_user", description = "Имя пользователя")
        @NotBlank(message = "Имя пользователя не может быть пустым")
        @Size(min = 3, max = 50, message = "Имя пользователя должно быть от 3 до 50 символов")
        @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Имя пользователя может содержать только буквы, цифры, _ и -")
        String username,

        @Schema(example = "Password123!", description = "Пароль пользователя")
        @NotBlank(message = "Пароль не может быть пустым")
        @Size(min = 8, max = 64, message = "Пароль должен быть от 8 до 64 символов")
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).*$", message = "Пароль должен содержать как минимум одну заглавную букву и одну цифру")
        String password,

        @Schema(example = "ADMIN", description = "Роль пользователя")
        Role role,

        @Schema(example = "1", description = "ID клиента")
        Long clientId
) {
}