package kg.nurtelekom.qacloud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CreateDirectoryForClientRequest {

    @NotBlank(message = "Имя директории не может быть пустым")
    @Pattern(
        regexp = "^[a-zA-Z0-9_-]+$",
        message = "Имя директории может содержать только латинские буквы, цифры, дефис (-) и подчеркивание (_)"
    )
    private String name;

    @NotNull(message = "ID клиента обязателен")
    private Long clientId;
}