package kg.nurtelekom.qacloud.dto.request;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClientRegistrationRequest(

        @Schema(example = "billing-service",
                description = "Уникальный system ID клиента")
        @Size(min = 3, max = 20, message = "System ID клиента должен быть от 3 до 20 символов")
        @Pattern(regexp = "^(?=.*[a-zA-Z])[a-zA-Z0-9_-]+$",
                message = "ID клиента может содержать только буквы, цифры, _ и -")
        String clientSystemId,

        @Schema(example = "Billing Service O!")
        @Size(min = 2, max = 50, message = "Имя должно быть от 2 до 20 символов")
        @Pattern(regexp = "^(?![0-9]+$)[a-zA-Zа-яА-Я0-9_\\- ]+$",
                message = "Имя клиента может содержать только буквы, цифры, _, - и пробелы")
        String name,

        @Schema(example = "123A!2@a")
        @Size(min = 8, max = 64, message = "Пароль должен быть от 8 до 64 символов")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*\\d).*$",
                message = "Пароль должен содержать как минимум одну заглавную букву и одну цифру"
        )
        String password
) {
}
