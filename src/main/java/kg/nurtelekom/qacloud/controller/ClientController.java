package kg.nurtelekom.qacloud.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kg.nurtelekom.qacloud.dto.request.ClientUpdateRequest;
import kg.nurtelekom.qacloud.dto.response.ClientFullResponse;
import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.security.model.ClientPrincipal;
import kg.nurtelekom.qacloud.security.model.UserJwtPrincipal;
import kg.nurtelekom.qacloud.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("api/v1/clients")
@RequiredArgsConstructor
@Tag(name = "Клиенты", description = "Управление клиентами")
@Validated
public class ClientController {
    private final ClientService service;

    @Operation(
            summary = "Получить всех клиентов",
            description = "Возвращает постраничный список всех зарегистрированных клиентов"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Успешно"),
            @ApiResponse(responseCode = "403", description = "Нет прав")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @GetMapping
    public ResponseEntity<PageResponse<ClientFullResponse>> getAllClients(
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Поле для сортировки", example = "name")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Направление сортировки", example = "asc")
            @RequestParam(defaultValue = "asc") String sortDirection
    ) {

        return ResponseEntity.ok(service.getAllActiveClients(page, size, sortBy, sortDirection));
    }

    @Operation(
            summary = "Получить всех удаленных клиентов",
            description = "Возвращает постраничный список всех удаленных клиентов"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Успешно"),
            @ApiResponse(responseCode = "403", description = "Нет прав")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @GetMapping("/deleted")
    public ResponseEntity<PageResponse<ClientFullResponse>> getAllDeletedClients(
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Поле для сортировки", example = "name")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Направление сортировки", example = "asc")
            @RequestParam(defaultValue = "asc") String sortDirection
    ) {
        return ResponseEntity.ok(service.getAllDeletedClients(page, size, sortBy, sortDirection));
    }

    @Operation(summary = "Получить клиента по его id")
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ClientFullResponse> getById(
            @Parameter(description = "ID клиента", example = "1")
            @PathVariable Long id) {

        return ResponseEntity.ok(service.getClientByIdFull(id));
    }

    @Operation(summary = "Получить клиента по его clientSystemId")
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @GetMapping("/client/{clientSystemId}")
    public ResponseEntity<ClientFullResponse> getByClientSystemId(
            @Parameter(description = "Client System ID клиента", example = "billing-service")
            @PathVariable("clientSystemId") String clientSystemId) {

        return ResponseEntity.ok(service.getClientByClientSystemId(clientSystemId));
    }

    @Operation(
            summary = "Обновить данные клиента",
            description = "Возвращает обновленного клиента"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Успешно"),
            @ApiResponse(responseCode = "403", description = "Нет прав")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'USER')")
    @PutMapping("/edit/{id}")
    public ResponseEntity<ClientFullResponse> updateClient(
            @Parameter(description = "ID клиента", example = "1")
            @PathVariable("id") Long id,
            @Parameter(description = "Данные для обновления клиента")
            @Valid @RequestBody ClientUpdateRequest request
    ) {
        return ResponseEntity.ok(service.updateClient(id, request));
    }

    @Operation(
            summary = "Софт удаление клиента",
            description = "Возвращает статус выполнения роута"
    )
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'USER')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteClient(
            @Parameter(description = "ID клиента", example = "1")
            @PathVariable("id") Long id) {

        service.softDeleteClientById(id);

        return ResponseEntity.ok("Клиент успешно удален");
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'USER')")
    @GetMapping("/me")
    public ResponseEntity<ClientFullResponse> getMyClient(
            @AuthenticationPrincipal UserJwtPrincipal user
    ) {

        return ResponseEntity.ok(service.getClientByClientSystemId(user.getClientSystemId()));
    }

    @Operation(
            summary = "Получить API ключ клиента",
            description = "Возвращает API ключ текущего клиента"
    )
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'USER')")
    @GetMapping("/me/api-key")
    public ResponseEntity<Map<String, String>> getMyApiKey(
            @AuthenticationPrincipal ClientPrincipal principal

    ) {
        ClientFullResponse client = service.getClientByClientSystemId(principal.clientSystemId());
        return ResponseEntity.ok(Map.of("apiKey", client.apiKey()));
    }

    @Operation(
            summary = "Обновить API ключ",
            description = "Генерирует новый API ключ для клиента"
    )
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'USER')")
    @PostMapping("/me/regenerate-api-key")
    public ResponseEntity<Map<String, String>> regenerateApiKey(
            @AuthenticationPrincipal ClientPrincipal principal
    ) {
        String newApiKey = service.regenerateApiKey(principal.clientSystemId());

        return ResponseEntity.ok(Map.of("apiKey", newApiKey));
    }
}
