package kg.nurtelekom.qacloud.service.impl;

import io.jsonwebtoken.Claims;
import kg.nurtelekom.qacloud.dto.auth.request.ApiKeyLoginRequest;
import kg.nurtelekom.qacloud.dto.auth.request.LoginRequest;
import kg.nurtelekom.qacloud.dto.auth.request.RefreshTokenRequest;
import kg.nurtelekom.qacloud.dto.auth.response.ApiKeyLoginResponse;
import kg.nurtelekom.qacloud.dto.auth.response.LoginResponse;
import kg.nurtelekom.qacloud.dto.request.ClientRegistrationRequest;
import kg.nurtelekom.qacloud.dto.response.ClientFullResponse;
import kg.nurtelekom.qacloud.enums.LogAction;
import kg.nurtelekom.qacloud.exception.BusinessException;
import kg.nurtelekom.qacloud.exception.CustomAuthenticationException;
import kg.nurtelekom.qacloud.mapper.ClientMapper;
import kg.nurtelekom.qacloud.mapper.RefreshTokenMapper;
import kg.nurtelekom.qacloud.model.Client;
import kg.nurtelekom.qacloud.model.RefreshToken;
import kg.nurtelekom.qacloud.repository.ClientRepository;
import kg.nurtelekom.qacloud.repository.RefreshTokenRepository;
import kg.nurtelekom.qacloud.security.JwtService;
import kg.nurtelekom.qacloud.security.JwtUserDetailsService;
import kg.nurtelekom.qacloud.security.model.UserJwtPrincipal;
import kg.nurtelekom.qacloud.service.AccessLogService;
import kg.nurtelekom.qacloud.service.AuthService;
import kg.nurtelekom.qacloud.service.UserService;
import kg.nurtelekom.qacloud.util.ApiKeyGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final JwtService jwtService;
    private final JwtUserDetailsService jwtUserDetailsService;
    private final AuthenticationManager authenticationManager;
    private final ClientRepository clientRepository;
    private final ClientMapper mapper;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenMapper refreshTokenMapper;
    private final UserService userService;
    private final AccessLogService accessLogService;

    @Transactional
    public ClientFullResponse register(ClientRegistrationRequest request) {

        if (clientRepository.existsByClientSystemId(request.clientSystemId())) {
            throw new BusinessException("Сервис с client id: %s уже зарегистрирован"
                    .formatted(request.clientSystemId()));
        }

        Client client = mapper.fromClientRequestToClient(request, "null");
        client.setApiKey(ApiKeyGenerator.generateApiKey());

        Long clientId = clientRepository.createClient(client);
        client.setId(clientId);

        client.setStoragePath(client.getClientSystemId());

        clientRepository.updateClient(client);

        userService.createAdminUserForClient(clientId, client.getClientSystemId(), request.password());

        return mapper.toFullResponseDto(client);
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {

        UserJwtPrincipal userJwtPrincipal = authenticateUser(loginRequest);
        TokenPair tokens = generateAndSaveTokens(userJwtPrincipal);
        ClientFullResponse client = getClientInfo(userJwtPrincipal.getClientSystemId());

        return LoginResponse.builder()
                .accessToken(tokens.accessToken())
                .refreshToken(tokens.refreshToken())
                .client(client)
                .build();
    }

    @Override
    public LoginResponse refresh(RefreshTokenRequest request) {

        Claims claims = extractRefreshClaims(request);

        RefreshToken storedToken = getRefreshToken(request);

        if (storedToken.isRevoked()) {
            throw new BusinessException("Refresh токен был отозван");
        }

        if (storedToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Истек срок действия Refresh токена");
        }

        UserJwtPrincipal userJwtPrincipal = (UserJwtPrincipal)
                jwtUserDetailsService.loadUserByUsername(claims.getSubject());

        refreshTokenRepository.revokeAllByClientId(userJwtPrincipal.getClientId());

        TokenPair tokens = generateAndSaveTokens(userJwtPrincipal);
        ClientFullResponse client = getClientInfo(userJwtPrincipal.getClientSystemId());

        accessLogService.logAction(
                userJwtPrincipal.getClientId(),
                userJwtPrincipal.getUserId(),
                userJwtPrincipal.getUsername(),
                LogAction.REFRESH_TOKEN,
                "refresh_token",
                true,
                "Токен успешно обновлен"
        );

        return LoginResponse.builder()
                .accessToken(tokens.accessToken())
                .refreshToken(tokens.refreshToken())
                .client(client)
                .build();
    }

    @Override
    public void logout(RefreshTokenRequest request) {

        Claims claims = extractRefreshClaims(request);

        if (!"REFRESH".equals(claims.get("type", String.class))) {
            throw new BusinessException("Не верный тип токена");
        }

        RefreshToken storedToken = getRefreshToken(request);

        if (storedToken.isRevoked()) {
            return;
        }

        refreshTokenRepository.revokeByToken(request.refreshToken());

        // Логируем выход
        accessLogService.logAction(
                storedToken.getUserId(),
                storedToken.getUserId(),
                claims.getSubject(),
                LogAction.LOGOUT,
                "logout",
                true,
                "Пользователь успешно вышел из системы"
        );
    }

    @Override
    public ApiKeyLoginResponse loginWithApiKey(ApiKeyLoginRequest request) {

        Client client = clientRepository
                .findByApiKey(request.getApiKey())
                .orElseThrow(() -> new CustomAuthenticationException("Неверный API ключ"));

        String accessToken = jwtService.generateAccessTokenForClient(client.getId(), client.getClientSystemId());

        return new ApiKeyLoginResponse(accessToken, client.getId(), client.getClientSystemId());
    }

    private Claims extractRefreshClaims(RefreshTokenRequest request) {
        String token = request.refreshToken();

        Claims claims = jwtService.extractAllClaimsAllowExpired(token);

        if (!"REFRESH".equals(claims.get("type", String.class))) {
            throw new BusinessException("Не верный тип токена");
        }

        return claims;
    }

    private RefreshToken getRefreshToken(RefreshTokenRequest request) {

        return refreshTokenRepository
                .findByToken(request.refreshToken())
                .orElseThrow(() -> new BusinessException("Refresh токен не найден"));
    }

    private UserJwtPrincipal authenticateUser(LoginRequest loginRequest) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                loginRequest.getUsername(),
                                loginRequest.getPassword()
                        )
                );

        return (UserJwtPrincipal) authentication.getPrincipal();
    }

    private TokenPair generateAndSaveTokens(UserJwtPrincipal userJwtPrincipal) {
        String accessToken = jwtService.generateAccessToken(userJwtPrincipal);
        String refreshToken = jwtService.generateRefreshToken(userJwtPrincipal);

        RefreshToken refreshTokenEntity = refreshTokenMapper.getRefreshToken(refreshToken, userJwtPrincipal.getUserId());
        refreshTokenRepository.save(refreshTokenEntity);

        return new TokenPair(accessToken, refreshToken);
    }

    private ClientFullResponse getClientInfo(String clientSystemId) {

        return mapper.toFullResponseDto(
                clientRepository
                        .findByClientSystemId(clientSystemId)
                        .orElseThrow(() -> new BusinessException("Клиент не найден"))
        );
    }

    private record TokenPair(String accessToken, String refreshToken) {
    }

}
