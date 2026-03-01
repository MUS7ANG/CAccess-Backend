package kg.nurtelekom.qacloud.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kg.nurtelekom.qacloud.dto.auth.request.LoginRequest;
import kg.nurtelekom.qacloud.dto.request.UserCreateRequest;
import kg.nurtelekom.qacloud.dto.request.UserUpdateRequest;
import kg.nurtelekom.qacloud.dto.response.UserResponse;
import kg.nurtelekom.qacloud.model.User;
import kg.nurtelekom.qacloud.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Юзеры", description = "Управление юзерами")
public class UserController {
    private final UserService userService;

    @Operation(
            summary = "Создать пользователя",
            description = "Создает нового пользователя"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Пользователь успешно создан"),
            @ApiResponse(responseCode = "400", description = "Неверные данные запроса"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "409", description = "Пользователь с таким именем уже существует")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Parameter(description = "Данные для создания пользователя")
            @Valid @RequestBody UserCreateRequest request) {

        return new ResponseEntity<>(userService.createUser(request), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Получить пользователя по ID",
            description = "Возвращает данные пользователя по указанному ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь найден"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @Parameter(description = "ID пользователя", example = "1")
            @PathVariable Long id) {

        return ResponseEntity.ok(userService.getUserById(id));
    }

    @Operation(
            summary = "Получить всех пользователей",
            description = "Возвращает список всех пользователей"
    )
    @ApiResponse(responseCode = "200", description = "Список пользователей")
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @Operation(
            summary = "Получить пользователей по ID клиента",
            description = "Возвращает список пользователей для указанного клиента"
    )
    @ApiResponse(responseCode = "200", description = "Список пользователей клиента")
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<UserResponse>> getUsersByClientId(
            @Parameter(description = "ID клиента", example = "1")
            @PathVariable Long clientId) {

        return ResponseEntity.ok(userService.getUsersByClientId(clientId));
    }

    @Operation(
            summary = "Обновить пользователя",
            description = "Обновляет данные пользователя"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь успешно обновлен"),
            @ApiResponse(responseCode = "400", description = "Неверные данные запроса"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "ID пользователя", example = "1")
            @PathVariable Long id,
            @Parameter(description = "Новые данные пользователя")
            @Valid @RequestBody UserUpdateRequest request) {

        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @Operation(
            summary = "Удалить пользователя",
            description = "Удаляет пользователя по указанному ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Пользователь успешно удален"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID пользователя", example = "1")
            @PathVariable Long id) {

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Создать администратора для клиента",
            description = "Создает нового пользователя с ролью администратора для указанного клиента"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Пользователь успешно создан"),
            @ApiResponse(responseCode = "400", description = "Неверные данные запроса"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "409", description = "Пользователь с таким именем уже существует")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @PostMapping("/admin")
    public ResponseEntity<User> createAdminUser(
            @Parameter(description = "Данные для создания пользователя")
            @RequestBody LoginRequest loginRequest,
            @Parameter(description = "ID клиента (опционально)", example = "1")
            @RequestParam(required = false) Long clientId) {

        return new ResponseEntity<>(userService
                .createAdminUserForClient(clientId, loginRequest.getUsername(), loginRequest.getPassword()),
                HttpStatus.CREATED);
    }
}
