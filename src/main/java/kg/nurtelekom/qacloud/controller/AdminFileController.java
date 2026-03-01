package kg.nurtelekom.qacloud.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import kg.nurtelekom.qacloud.dto.response.AdminStoredFilesResponse;
import kg.nurtelekom.qacloud.dto.response.ClientFullResponse;
import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.model.Client;
import kg.nurtelekom.qacloud.model.Directory;
import kg.nurtelekom.qacloud.model.StoredFile;
import kg.nurtelekom.qacloud.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Администрирование", description = "Управление файлами и клиентами для администраторов")
public class AdminFileController {

    private final ClientService clientService;
    private final ArchiveService archiveService;
    private final AdminFileService adminFileService;
    private final FileUploadService fileService;
    private final DirectoryService directoryService;

    @Operation(
            summary = "Получить все файлы в системе",
            description = "Возвращает постраничный список всех файлов в системе с информацией о клиентах"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Успешно получен список файлов"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @GetMapping("/allfiles")
    public ResponseEntity<PageResponse<AdminStoredFilesResponse>> getAllFiles(
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Поле для сортировки", example = "filename")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Направление сортировки", example = "asc")
            @RequestParam(defaultValue = "asc") String sortDirection
    ) {
        return ResponseEntity.ok(adminFileService.getAllFiles(page, size, sortBy, sortDirection));
    }

    @Operation(
            summary = "Полное удаление клиента",
            description = "Безвозвратно удаляет заблокированного клиента и все его данные из системы"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Клиент успешно удален"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден")
    })
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    @DeleteMapping("/hard/{clientId}")
    public ResponseEntity<String> hardDeleteClient(
            @Parameter(description = "ID клиента для удаления", example = "1")
            @PathVariable Long clientId
    ) {

        clientService.hardDeleteBlockedClient(clientId);

        return ResponseEntity.ok("Клиент и все его данные полностью удалены");
    }

    @Operation(
            summary = "Мягкое удаление файла",
            description = "Перемещает файл в архивную папку клиента для мягкого удаления"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Файл успешно перемещен в архив"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "404", description = "Файл не найден")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'API')")
    @DeleteMapping("/file/soft/{fileId}")
    public ResponseEntity<String> softDeleteFile(
            @Parameter(description = "ID файла для удаления", example = "1")
            @PathVariable Long fileId
    ) {

        StoredFile file = fileService.getFileById(fileId);
        archiveService.moveFileToArchive(file);

        return ResponseEntity.ok("Файл удален");
    }

    @Operation(
            summary = "Полное удаление файла",
            description = "Безвозвратно удаляет файл из системы. Файл должен быть сначала мягко удален"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Файл успешно удален"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "404", description = "Файл не найден")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @DeleteMapping("/file/hard/{fileId}")
    public ResponseEntity<String> hardDeleteFile(
            @Parameter(description = "ID файла для полного удаления", example = "1")
            @PathVariable Long fileId
    ) {

        fileService.hardDeleteFile(fileId);

        return ResponseEntity.ok("Файл полностью удален");
    }

    @Operation(
            summary = "Поиск клиентов",
            description = "Поиск клиентов по различным критериям: ID, системному ID или имени"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Результаты поиска получены"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @GetMapping("/client/search")
    public ResponseEntity<PageResponse<Client>> searchClients(
            @Parameter(description = "ID клиента", example = "1")
            @RequestParam(required = false) Long id,
            @Parameter(description = "Системный ID клиента", example = "billing-service")
            @RequestParam(required = false) String systemId,
            @Parameter(description = "Имя клиента", example = "Billing Service")
            @RequestParam(required = false) String name,
            @Parameter(description = "Поле для сортировки", example = "name")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Направление сортировки", example = "asc")
            @RequestParam(defaultValue = "asc") String sortDirection,
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(clientService.searchClients(id, systemId, name, sortBy, sortDirection, page, size));
    }

    @Operation(
            summary = "Поиск файлов",
            description = "Поиск файлов по различным критериям: ID, имени файла или диапазону дат"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Результаты поиска получены"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'API')")
    @GetMapping("/file/search")
    public ResponseEntity<PageResponse<StoredFile>> searchFiles(
            @Parameter(description = "ID файла", example = "1")
            @RequestParam(required = false) Long fileId,
            @Parameter(description = "Имя файла", example = "document.pdf")
            @RequestParam(required = false) String filename,
            @Parameter(description = "Дата начала поиска", example = "2024-01-01")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateFrom,
            @Parameter(description = "Дата окончания поиска", example = "2024-12-31")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateTo,
            @Parameter(description = "Поле для сортировки", example = "filename")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Направление сортировки", example = "asc")
            @RequestParam(defaultValue = "asc") String sortDirection,
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(fileService.searchFilesForAdmin(
                fileId, filename, dateFrom, dateTo, sortBy, sortDirection, page, size
        ));
    }


    @Operation(
            summary = "Поиск директорий",
            description = "Поиск директорий по различным критериям: ID директории, имени или ID клиента"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Результаты поиска получены"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'API')")
    @GetMapping("/directories/search")
    public ResponseEntity<PageResponse<Directory>> searchDirectories(
            @Parameter(description = "ID директории", example = "1")
            @RequestParam(required = false) Long directoryId,
            @Parameter(description = "Имя директории", example = "documents")
            @RequestParam(required = false) String name,
            @Parameter(description = "ID клиента", example = "1")
            @RequestParam(required = false) Long clientId,
            @Parameter(description = "Поле для сортировки", example = "name")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Направление сортировки", example = "asc")
            @RequestParam(defaultValue = "asc") String sortDirection,
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(directoryService.searchDirectoriesForAdmin(
                directoryId, name, clientId, sortBy, sortDirection, page, size
        ));
    }

    @Operation(
            summary = "Получить всех удаленных клиентов",
            description = "Возвращает постраничный список всех удаленных клиентов"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Успешно получен список удаленных клиентов"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа")
    })
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    @GetMapping("/clients/deleted")
    public ResponseEntity<PageResponse<ClientFullResponse>> getDeletedClients(
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Поле для сортировки", example = "name")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Направление сортировки", example = "asc")
            @RequestParam(defaultValue = "asc") String sortDirection
    ) {
        return ResponseEntity.ok(clientService.getDeletedClients(page, size, sortBy, sortDirection));
    }

    @Operation(
            summary = "Получить все удаленные файлы",
            description = "Возвращает постраничный список всех удаленных файлов в системе"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Успешно получен список удаленных файлов"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'API')")
    @GetMapping("/files/deleted")
    public ResponseEntity<PageResponse<AdminStoredFilesResponse>> getAllDeletedFiles(
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Поле для сортировки", example = "filename")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Направление сортировки", example = "asc")
            @RequestParam(defaultValue = "asc") String sortDirection
    ) {
        return ResponseEntity.ok(adminFileService.getAllDeletedFiles(page, size, sortBy, sortDirection));
    }

    @Operation(
            summary = "Получить удаленные файлы клиента",
            description = "Возвращает постраничный список удаленных файлов определенного клиента"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Успешно получен список удаленных файлов клиента"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'API')")
    @GetMapping("/clients/{clientId}/files/deleted")
    public ResponseEntity<PageResponse<AdminStoredFilesResponse>> getClientDeletedFiles(
            @Parameter(description = "ID клиента", example = "1")
            @PathVariable Long clientId,
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(adminFileService.getClientDeletedFiles(clientId, page, size));
    }

}
