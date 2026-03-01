package kg.nurtelekom.qacloud.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import kg.nurtelekom.qacloud.dto.response.StoredFileUploadResponse;
import kg.nurtelekom.qacloud.service.FileUploadService;
import kg.nurtelekom.qacloud.validation.ValidFile;
import kg.nurtelekom.qacloud.validation.ValidFileList;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("api/v1/uploads")
@RequiredArgsConstructor
@Validated
@Tag(name = "Загрузка файлов", description = "Прием файлов от клиента на сервер")
public class FileUploadController {

    private final FileUploadService uploadService;

    @Operation(
            summary = "Загрузка одного файла",
            description = "Загружает один файл в указанную директорию клиента"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Файл успешно загружен"),
            @ApiResponse(responseCode = "400", description = "Неверные данные файла или параметры"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "413", description = "Файл слишком большой")
    })
    @PostMapping("/upload-single")
    public ResponseEntity<StoredFileUploadResponse> upload(
            @Parameter(description = "Файл для загрузки")
            @RequestPart("file") @ValidFile MultipartFile file,
            @Parameter(description = "ID клиента (опционально, для админов)", example = "1")
            @RequestParam(required = false) Long clientId,
            @Parameter(description = "Имя директории для сохранения", example = "documents")
            @RequestParam String directoryName
    ) {

        return ResponseEntity.ok(
                uploadService.uploadSingle(file, clientId, directoryName)
        );

    }

    @Operation(
            summary = "Загрузка нескольких файлов",
            description = "Загружает несколько файлов одновременно в указанную директорию"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Файлы успешно загружены"),
            @ApiResponse(responseCode = "400", description = "Неверные данные файлов или параметры"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "413", description = "Один или несколько файлов слишком большие")
    })
    @PostMapping("/upload-multiple")
    public ResponseEntity<List<StoredFileUploadResponse>> uploadMultiple(
            @Parameter(description = "Список файлов для загрузки")
            @RequestPart("files") @ValidFileList List<MultipartFile> files,
            @Parameter(description = "ID клиента (опционально, для админов)", example = "1")
            @RequestParam(required = false) Long clientId,
            @Parameter(description = "Имя директории для сохранения", example = "documents")
            @RequestParam String directoryName
    ) {

        return ResponseEntity.ok(
                uploadService.uploadMany(files, clientId, directoryName)
        );
    }
}