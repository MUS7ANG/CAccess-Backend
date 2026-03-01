package kg.nurtelekom.qacloud.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.model.ClientAccessLog;
import kg.nurtelekom.qacloud.service.AccessLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/logs")
@RequiredArgsConstructor
@Tag(name = "Логи доступа", description = "Просмотр и управление логами действий пользователей")
public class AccessLogController {
    
    private final AccessLogService accessLogService;

    @Operation(
            summary = "Получить все логи системы",
            description = "Возвращает постраничный список всех логов действий в системе (только для супер-админов)"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список логов получен"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа")
    })
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    @GetMapping
    public ResponseEntity<PageResponse<ClientAccessLog>> getAllLogs(
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20")
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(accessLogService.getAllLogs(page, size));
    }

    @Operation(
            summary = "Получить логи клиента",
            description = "Возвращает постраничный список логов действий конкретного клиента"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список логов клиента получен"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'USER')")
    @GetMapping("/client/{clientId}")
    public ResponseEntity<PageResponse<ClientAccessLog>> getClientLogs(
            @Parameter(description = "ID клиента", example = "1")
            @PathVariable Long clientId,
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20")
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(accessLogService.getLogsByClientId(clientId, page, size));
    }

    @Operation(
            summary = "Получить логи за период",
            description = "Возвращает логи клиента за указанный период времени"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Логи за период получены"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @GetMapping("/client/{clientId}/range")
    public ResponseEntity<List<ClientAccessLog>> getLogsByDateRange(
            @Parameter(description = "ID клиента", example = "1")
            @PathVariable Long clientId,
            @Parameter(description = "Дата начала периода", example = "2024-01-01T00:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @Parameter(description = "Дата окончания периода", example = "2024-12-31T23:59:59")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return ResponseEntity.ok(accessLogService.getLogsByDateRange(clientId, from, to));
    }

    @Operation(
            summary = "Очистить старые логи",
            description = "Удаляет логи старше указанного количества дней"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Старые логи успешно удалены"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа")
    })
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    @DeleteMapping("/cleanup")
    public ResponseEntity<String> cleanupOldLogs(
            @Parameter(description = "Количество дней для хранения логов", example = "90")
            @RequestParam(defaultValue = "90") int daysToKeep
    ) {
        accessLogService.cleanupOldLogs(daysToKeep);
        return ResponseEntity.ok("Старые логи успешно удалены");
    }
}