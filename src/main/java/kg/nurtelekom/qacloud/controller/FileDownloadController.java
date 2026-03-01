package kg.nurtelekom.qacloud.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import kg.nurtelekom.qacloud.dto.response.DownloadedFile;
import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.dto.response.StoredFileListResponse;
import kg.nurtelekom.qacloud.dto.response.StoredFileUploadResponse;
import kg.nurtelekom.qacloud.service.FileDownloadService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("api/v1/downloads")
@RequiredArgsConstructor
@Tag(name = "Выгрузка файлов", description = "Передача файлов с сервера клиенту")
public class FileDownloadController {

    private final FileDownloadService downloadService;

    @GetMapping("/public/{fileId}")
    public ResponseEntity<Resource> downloadFileByIdPublic(
            @Parameter(description = "ID файла для скачивания", example = "1")
            @PathVariable Long fileId
    ) {

        DownloadedFile result = downloadService.loadFilePublic(fileId);

        StoredFileUploadResponse file = result.storedFile();
        FileSystemResource resource = result.resource();

        return ResponseEntity
                .ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodeFilename(resource.getFilename()))
                .contentLength(result.length())
                .body(resource);
    }

    @Operation(
            summary = "Скачать файл по ID",
            description = "Загружает файл по его уникальному идентификатору"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Файл успешно загружен"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "404", description = "Файл не найден")
    })
    @GetMapping("/file/{fileId}")
    public ResponseEntity<Resource> downloadFileById(
            @Parameter(description = "ID файла для скачивания", example = "1")
            @PathVariable Long fileId
    ) {

        DownloadedFile result = downloadService.loadFile(fileId);

        StoredFileUploadResponse file = result.storedFile();
        FileSystemResource resource = result.resource();

        return ResponseEntity
                .ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodeFilename(resource.getFilename()))
                .contentLength(result.length())
                .body(resource);
    }


    @Operation(
            summary = "Получить список файлов",
            description = "Возвращает постраничный список файлов текущего клиента или указанного клиента"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список файлов получен"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа")
    })
    @GetMapping
    public ResponseEntity<PageResponse<StoredFileListResponse>> getMyFiles(
            @Parameter(description = "ID клиента (опционально, для админов)", example = "1")
            @RequestParam(required = false) Long clientId,
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @Min (value = 0) @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(
                downloadService.getFiles(clientId, page, size)
        );
    }

    @Operation(
            summary = "Получить архивные файлы",
            description = "Возвращает постраничный список удаленных (архивных) файлов"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список архивных файлов получен"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа")
    })
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN')")
    @GetMapping("/archive")
    public ResponseEntity<PageResponse<StoredFileListResponse>> getArchivedFiles(
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @Min (value = 0) @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @Max (value = 1000) @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Системный ID клиента для фильтрации", example = "billing-service")
            @RequestParam(required = false) String clientSystemId
    ) {
        return ResponseEntity.ok(downloadService.getArchivedFiles(page, size, clientSystemId));
    }



    private String encodeFilename(String filename) {
        return URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
    }
}

