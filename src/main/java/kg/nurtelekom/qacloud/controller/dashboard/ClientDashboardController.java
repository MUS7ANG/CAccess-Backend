package kg.nurtelekom.qacloud.controller.dashboard;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import kg.nurtelekom.qacloud.dto.dashboard.ClientFileStatsDto;
import kg.nurtelekom.qacloud.service.dashboard.ClientFileStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clients/dashboard")
@RequiredArgsConstructor
@Tag(name = "Панель клиента", description = "Статистика и аналитика по конкретному клиенту")
public class ClientDashboardController {
    private final ClientFileStatsService clientFileStatsService;

    @Operation(
            summary = "Получить статистику файлов клиента",
            description = "Возвращает детальную статистику по файлам указанного клиента"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Статистика получена"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден")
    })
    @GetMapping("/files")
    public ResponseEntity<ClientFileStatsDto> getClientFileStats(
            @Parameter(description = "ID клиента", example = "1")
            @RequestParam Long clientId) {

        return new ResponseEntity<>(clientFileStatsService.getClientDashboard(clientId), HttpStatus.OK);
    }
}
