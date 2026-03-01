package kg.nurtelekom.qacloud.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kg.nurtelekom.qacloud.dto.auth.request.LoginRequest;
import kg.nurtelekom.qacloud.dto.auth.request.RefreshTokenRequest;
import kg.nurtelekom.qacloud.dto.auth.request.ApiKeyLoginRequest;
import kg.nurtelekom.qacloud.dto.auth.response.ApiKeyLoginResponse;
import kg.nurtelekom.qacloud.dto.auth.response.LoginResponse;
import kg.nurtelekom.qacloud.dto.request.ClientRegistrationRequest;
import kg.nurtelekom.qacloud.dto.response.ClientFullResponse;
import kg.nurtelekom.qacloud.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Авторизация", description = "Управление авторизацией клиентов")
@Validated
@Slf4j
public class AuthController {
    private final AuthService service;

    @Operation(
            summary = "Создать клиента",
            description = "Возвращает полную информацию о зарегистрированном клиенте включая API ключ"
    )
    @PostMapping("/register")
    public ResponseEntity<ClientFullResponse> registerClient(@Valid @RequestBody ClientRegistrationRequest clientRegistrationRequest) {
        return new ResponseEntity<>(service.register(clientRegistrationRequest), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Логин клиента",
            description = "Авторизация под ролью клиента или админа с получением jwt токена"
    )

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return new ResponseEntity<>(service.login(request), HttpStatus.OK);
    }

    @Operation(
            summary = "Логин через API key",
            description = "Авторизация клиента через API ключ"
    )
    @PostMapping("/api-key")
    public ResponseEntity<ApiKeyLoginResponse> loginWithApiKey(@RequestBody ApiKeyLoginRequest request) {

        return new ResponseEntity<>(service.loginWithApiKey(request), HttpStatus.OK);
    }

    @Operation(
            summary = "Получение refresh токена",
            description = "Метод для обновления токенов"
    )
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@RequestBody RefreshTokenRequest request) {

        return new ResponseEntity<>(service.refresh(request), HttpStatus.OK);
    }

    @Operation(
            summary = "Логаут клиента",
            description = "Выход из текущей сессии"
    )
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestBody RefreshTokenRequest request
    ) {
        service.logout(request);

        return ResponseEntity.noContent().build();
    }

}
