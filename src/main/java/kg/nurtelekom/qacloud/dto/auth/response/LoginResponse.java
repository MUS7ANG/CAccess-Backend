package kg.nurtelekom.qacloud.dto.auth.response;

import kg.nurtelekom.qacloud.dto.response.ClientFullResponse;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoginResponse {

    private String accessToken;
    private String refreshToken;
    private ClientFullResponse client;
}
