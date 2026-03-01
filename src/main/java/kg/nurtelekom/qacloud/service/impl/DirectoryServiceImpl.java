package kg.nurtelekom.qacloud.service.impl;

import kg.nurtelekom.qacloud.dto.response.DirectoryResponse;
import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.enums.LogAction;
import kg.nurtelekom.qacloud.exception.BusinessException;
import kg.nurtelekom.qacloud.exception.ClientAccessViolationException;
import kg.nurtelekom.qacloud.exception.DirectoryNotFoundException;
import kg.nurtelekom.qacloud.mapper.DirectoryMapper;
import kg.nurtelekom.qacloud.model.Client;
import kg.nurtelekom.qacloud.model.Directory;
import kg.nurtelekom.qacloud.repository.DirectoryRepository;
import kg.nurtelekom.qacloud.security.AuthenticationResolver;
import kg.nurtelekom.qacloud.service.AccessLogService;
import kg.nurtelekom.qacloud.service.ClientService;
import kg.nurtelekom.qacloud.service.DirectoryService;
import kg.nurtelekom.qacloud.service.StorageService;
import kg.nurtelekom.qacloud.util.DirectoryNameValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DirectoryServiceImpl implements DirectoryService {
    private final DirectoryRepository repository;
    private final DirectoryMapper mapper;
    private final ClientService clientService;
    private final StorageService storageService;
    private final AuthenticationResolver authResolver;
    private final AccessLogService accessLogService;

    @Transactional
    @Override
    public DirectoryResponse createMyDirectory(String name) {

        Long clientId = authResolver.getClientId();
        Client client = clientService.getClientEntityById(clientId);

        return createDirectoryInternal(name, client);
    }

    @Override
    public DirectoryResponse createDirectoryForClient(String name, Long clientId) {

        Long effectiveClientId = clientService.resolveEffectiveClientId(clientId);
        Client client = clientService.getClientEntityById(effectiveClientId);

        return createDirectoryInternal(name, client);
    }

    @Override
    public Directory getUploadTargetDirectory(String name, Long clientId) {

        Directory directory = repository
                .findByNameAndClient(name, clientId)
                .orElseThrow(() ->
                        new DirectoryNotFoundException("Директория не найдена")
                );

        if (directory.isSystem()) {
            throw new ClientAccessViolationException(
                    "Загрузка в системные директории запрещена"
            );
        }

        if (directory.isDeleted()) {
            throw new BusinessException("Директория удалена");
        }

        return directory;
    }


    @Override
    public PageResponse<DirectoryResponse> getMyDirectories(int page, int size) {

        Long clientId = authResolver.getClientId();
        PageResponse<Directory> directoriesPage = repository.findAllByClient(clientId, page, size);

        List<DirectoryResponse> content = mapper.toResponseList(directoriesPage.content());

        return new PageResponse<>(content, directoriesPage.totalElements(), directoriesPage.totalPages());
    }


    @Override
    public PageResponse<DirectoryResponse> getDirectoriesByClientId(Long clientId, int page, int size) {

        Long effectiveClientId = clientService.resolveEffectiveClientId(clientId);
        PageResponse<Directory> directoriesPage = repository.findAllByClient(effectiveClientId, page, size);

        List<DirectoryResponse> content = mapper.toResponseList(directoriesPage.content());

        return new PageResponse<>(content, directoriesPage.totalElements(), directoriesPage.totalPages());
    }

    @Override
    public void delete(String name, Long clientId) {

        int updated = repository.softDeleteByNameAndClient(name, clientId);

        if (updated == 0) {
            throw new BusinessException("Директория не найдена или не может быть удалена");
        }

        accessLogService.logAction(
                LogAction.DELETE_DIRECTORY,
                "directory_name:" + name + ",client_id:" + clientId,
                true,
                "Директория успешно удалена"
        );
    }

    @Override
    public PageResponse<DirectoryResponse> getAllDirectories(int page, int size) {
        PageResponse<Directory> directories = repository.findAllDirectories(page, size);

        return new PageResponse<>(
                mapper.toResponseList(directories.content()),
                directories.totalElements(),
                directories.totalPages()
        );
    }

    @Override
    public PageResponse<Directory> searchDirectoriesForAdmin(Long directoryId, String name, Long clientId, String sortBy, String sortDirection, int page, int size) {
        if (directoryId == null
                && (name == null || name.isBlank())
                && clientId == null) {

            throw new BusinessException(
                    "Укажите хотя бы один параметр для поиска директорий"
            );
        }

        return repository.searchDirectoriesForAdmin(
                directoryId, name, clientId, sortBy, sortDirection, page, size
        );
    }

    @Override
    public PageResponse<Directory> searchMyDirectories(Long directoryId, String name, int page, int size) {
        if (directoryId == null && (name == null || name.isBlank())) {
            throw new BusinessException(
                    "Укажите id директории или её имя для поиска"
            );
        }

        Long clientId = authResolver.getClientId();

        return repository.searchMyDirectories(
                clientId,
                directoryId,
                name,
                page,
                size
        );
    }

    private DirectoryResponse createDirectoryInternal(String name, Client client) {

        validateName(name);

        if (repository.findByNameAndClient(name, client.getId()).isPresent()) {
            throw new BusinessException(
                    "Директория с наименованием '%s' уже существует".formatted(name)
            );
        }

        Path directoryPath = Paths.get(client.getStoragePath(), name);

        if (!storageService.directoryExists(directoryPath)) {
            storageService.createDirectories(directoryPath);
        }

        Directory directory = mapper.toEntity(client, name);

        Directory saved = repository.create(directory);

        accessLogService.logAction(
                LogAction.CREATE_DIRECTORY,
                "directory_name:" + name + ",client_id:" + client.getId(),
                true,
                "Директория успешно создана"
        );

        return mapper.toResponse(saved);
    }


    private void validateName(String name) {
        DirectoryNameValidator.validateDirectoryName(name);
    }
}
