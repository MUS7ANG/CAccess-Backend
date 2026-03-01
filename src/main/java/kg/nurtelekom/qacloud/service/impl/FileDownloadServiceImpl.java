package kg.nurtelekom.qacloud.service.impl;

import kg.nurtelekom.qacloud.dto.response.DownloadedFile;
import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.dto.response.StoredFileListResponse;
import kg.nurtelekom.qacloud.enums.LogAction;
import kg.nurtelekom.qacloud.enums.Role;
import kg.nurtelekom.qacloud.exception.ClientAccessViolationException;
import kg.nurtelekom.qacloud.exception.FileNotFoundOnDiskException;
import kg.nurtelekom.qacloud.exception.FileStorageException;
import kg.nurtelekom.qacloud.mapper.StoredFileMapper;
import kg.nurtelekom.qacloud.model.StoredFile;
import kg.nurtelekom.qacloud.repository.StoredFileRepository;
import kg.nurtelekom.qacloud.security.AuthenticationResolver;
import kg.nurtelekom.qacloud.service.AccessLogService;
import kg.nurtelekom.qacloud.service.ClientService;
import kg.nurtelekom.qacloud.service.FileDownloadService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileDownloadServiceImpl implements FileDownloadService {

    private final StoredFileRepository repository;
    private final StoredFileMapper mapper;
    private final AuthenticationResolver authResolver;
    private final ClientService clientService;
    private final AccessLogService accessLogService;

    public DownloadedFile loadFilePublic(Long fileId) {
        StoredFile file = repository
                .findById(fileId)
                .orElseThrow(() -> new FileNotFoundOnDiskException("Файл не найден"));

        Path path = getValidFilePath(file);
        long length = getFileLength(path);

        return new DownloadedFile(
                new FileSystemResource(path),
                mapper.toDto(file),
                length
        );
    }

    @Override
    public DownloadedFile loadFile(Long fileId) {

        StoredFile file = repository
                .findById(fileId)
                .orElseThrow(() -> new FileNotFoundOnDiskException("Файл не найден"));

        validateAccess(file);

        Path path = getValidFilePath(file);
        long length = getFileLength(path);

        accessLogService.logAction(
                LogAction.DOWNLOAD_FILE,
                "file_id:" + fileId,
                true,
                "Файл успешно скачан"
        );

        return new DownloadedFile(
                new FileSystemResource(path),
                mapper.toDto(file),
                length
        );
    }


    @Override
    public PageResponse<StoredFileListResponse> getFiles(Long requestedClientId, int page, int size) {

        Long effectiveClientId = clientService
                .resolveEffectiveClientId(requestedClientId);

        PageResponse<StoredFileListResponse> pageResult = repository
                .findAllByClientId(effectiveClientId, page, size);

        return new PageResponse<>(
                pageResult.content(),
                pageResult.totalElements(),
                pageResult.totalPages()
        );
    }


    @Override
    public PageResponse<StoredFileListResponse> getArchivedFiles(int page, int size, String clientSystemId) {
        PageResponse<StoredFile> pageResult = repository.findArchivedFiles(page, size, clientSystemId);

        List<StoredFileListResponse> dtoContent = mapper.fromEntityListToDto(pageResult.content());

        return new PageResponse<>(
                dtoContent,
                pageResult.totalElements(),
                pageResult.totalPages()
        );
    }

    private void validateAccess(StoredFile file) {

        Role role = authResolver.getRole();

        if (Role.SUPER_ADMIN.equals(role) || Role.ADMIN.equals(role)) {
            return;
        }

        Long currentClientId = authResolver.getClientId();

        if (!file.getClient().getId().equals(currentClientId)) {
            throw new ClientAccessViolationException(
                    "Вы не можете скачивать файлы другого клиента!"
            );
        }
    }

    private Path getValidFilePath(StoredFile file) {
        Path path = Paths.get(file.getPath());

        if (!Files.exists(path)) {
            throw new FileNotFoundOnDiskException("Файл не найден на диске: " + path);
        }

        if (Files.isDirectory(path)) {
            throw new FileStorageException("Ожидался файл, но получена директория: " + path);
        }

        return path;
    }

    private long getFileLength(Path path) {
        try {
            return Files.size(path);
        } catch (IOException e) {
            throw new FileStorageException("Не удалось определить размер файла: " + path, e);
        }
    }
}