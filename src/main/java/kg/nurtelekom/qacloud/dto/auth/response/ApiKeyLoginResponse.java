package kg.nurtelekom.qacloud.dto.auth.response;

public record ApiKeyLoginResponse(String accessToken, Long clientId, String clientSystemId) {
}
