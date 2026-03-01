package kg.nurtelekom.qacloud.dto.auth.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoginRequest {

    @Schema(example = "billing-service")
    private String username;

    @Schema(example = "123A!2@a")
    private String password;
}
