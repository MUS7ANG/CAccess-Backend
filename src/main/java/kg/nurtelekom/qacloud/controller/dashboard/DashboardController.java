package kg.nurtelekom.qacloud.controller.dashboard;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import kg.nurtelekom.qacloud.dto.dashboard.AllClientsFileStatsDto;
import kg.nurtelekom.qacloud.dto.dashboard.DashboardStatsDto;
import kg.nurtelekom.qacloud.service.dashboard.ClientFileStatsService;
import kg.nurtelekom.qacloud.service.dashboard.DashboardStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Общая панель", description = "Общая статистика и аналитика по всей системе")
public class DashboardController {

    private final DashboardStatsService dashboardStatsService;
    private final ClientFileStatsService clientFileStatsService;

    @Operation(
            summary = "Получить общую статистику",
            description = "Возвращает общую статистику по всей системе: количество клиентов, файлов, директорий и т.д."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Общая статистика получена")
    })
    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDto> getStats() {

        return new ResponseEntity<>(dashboardStatsService.getDashboardStats(), HttpStatus.OK);
    }

    @Operation(
            summary = "Получить топ клиентов по количеству файлов",
            description = "Возвращает список клиентов с наибольшим количеством файлов"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список топ клиентов получен")
    })
    @GetMapping("/clients/files")
    public ResponseEntity<List<AllClientsFileStatsDto>> getClientFileStats(
            @Parameter(description = "Максимальное количество клиентов в результате", example = "10")
            @RequestParam(defaultValue = "10") int limit
    ) {
        return new ResponseEntity<>(clientFileStatsService.getTopClientsByFileCount(limit), HttpStatus.OK);
    }

    @Operation(
            summary = "Получить общий размер всех файлов",
            description = "Возвращает общий размер всех файлов в системе в байтах"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Общий размер получен")
    })
    @GetMapping("/clients/files/total-size")
    public ResponseEntity<Double> getTotalSizeBytes() {

        return new ResponseEntity<>(clientFileStatsService.getTotalSizeBytes(), HttpStatus.OK);
    }
}
