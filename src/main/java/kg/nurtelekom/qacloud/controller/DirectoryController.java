package kg.nurtelekom.qacloud.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kg.nurtelekom.qacloud.dto.request.CreateDirectoryForClientRequest;
import kg.nurtelekom.qacloud.dto.request.CreateDirectoryRequest;
import kg.nurtelekom.qacloud.dto.response.DirectoryResponse;
import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.model.Directory;
import kg.nurtelekom.qacloud.service.DirectoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/directories")
@Tag(name = "Директории", description = "Управление директориями клиентов")
public class DirectoryController {

    private final DirectoryService service;

    @Operation(
            summary = "Создание директории в хранилище клиента",
            description = "Создает новую директорию в хранилище текущего клиента"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Директория успешно создана"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "409", description = "Директория с таким именем уже существует")
    })
    @PostMapping
    public ResponseEntity<DirectoryResponse> createMyDirectory(
            @Valid @RequestBody CreateDirectoryRequest request
    ) {
        return new ResponseEntity<>(service.createMyDirectory(request.getName()), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Создание директории для указанного клиента",
            description = "Создает новую директорию в хранилище выбранного клиента (только для администраторов)"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Директория успешно создана"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден")
    })
    @PostMapping("/admin/create")
    public ResponseEntity<DirectoryResponse> createDirectoryForClient(
            @Valid @RequestBody CreateDirectoryForClientRequest request
    ) {

        return new ResponseEntity<>(service.createDirectoryForClient(request.getName(), request.getClientId()), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Получить все директории текущего клиента",
            description = "Возвращает постраничный список всех директорий авторизованного клиента"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список директорий получен"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа")
    })
    @GetMapping("/me")
    public ResponseEntity<PageResponse<DirectoryResponse>> getMyDirectories(
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size) {

        return new ResponseEntity<>(service.getMyDirectories(page, size), HttpStatus.OK);
    }

    @Operation(
            summary = "Получить все директории определенного клиента",
            description = "Возвращает постраничный список всех директорий указанного клиента"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список директорий получен"),
            @ApiResponse(responseCode = "403",
                    description = "Только администратор имеет право просматривать директории клиентов"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден")
    })
    @GetMapping("/{clientId}")
    public ResponseEntity<PageResponse<DirectoryResponse>> getDirectoriesByClient(
            @Parameter(description = "ID клиента", example = "1")
            @PathVariable("clientId") Long clientId,
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size
    ) {
        return new ResponseEntity<>(service.getDirectoriesByClientId(clientId, page, size), HttpStatus.OK);
    }

    @Operation(
            summary = "Получить все директории на сервере",
            description = "Возвращает постраничный список всех директорий в системе"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список всех директорий получен"),
            @ApiResponse(responseCode = "403",
                    description = "Только администратор имеет право просматривать все директории")
    })
    @GetMapping
    public ResponseEntity<PageResponse<DirectoryResponse>> getAllDirectories(
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size) {

        return new ResponseEntity<>(service.getAllDirectories(page, size), HttpStatus.OK);
    }

    @Operation(
            summary = "Поиск среди своих директорий",
            description = "Поиск директорий текущего клиента по ID или имени"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Результаты поиска получены"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа")
    })
    @GetMapping("/my/search")
    public ResponseEntity<PageResponse<Directory>> searchMyDirectories(
            @Parameter(description = "ID директории", example = "1")
            @RequestParam(required = false) Long directoryId,
            @Parameter(description = "Имя директории", example = "documents")
            @RequestParam(required = false) String name,
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.searchMyDirectories(
                directoryId,
                name,
                page,
                size
        ));
    }

}