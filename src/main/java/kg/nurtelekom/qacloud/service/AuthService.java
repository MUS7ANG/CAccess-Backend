package kg.nurtelekom.qacloud.service;

import kg.nurtelekom.qacloud.dto.auth.request.ApiKeyLoginRequest;
import kg.nurtelekom.qacloud.dto.auth.request.LoginRequest;
import kg.nurtelekom.qacloud.dto.auth.request.RefreshTokenRequest;
import kg.nurtelekom.qacloud.dto.auth.response.ApiKeyLoginResponse;
import kg.nurtelekom.qacloud.dto.auth.response.LoginResponse;
import kg.nurtelekom.qacloud.dto.request.ClientRegistrationRequest;
import kg.nurtelekom.qacloud.dto.response.ClientFullResponse;

public interface AuthService {
    LoginResponse login(LoginRequest loginRequest);

    ClientFullResponse register(ClientRegistrationRequest request);

    LoginResponse refresh(RefreshTokenRequest request);

    void logout(RefreshTokenRequest request);

    ApiKeyLoginResponse loginWithApiKey(ApiKeyLoginRequest request);
}
