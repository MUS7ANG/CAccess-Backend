package kg.nurtelekom.qacloud.service.impl;

import kg.nurtelekom.qacloud.mapper.DirectoryMapper;
import kg.nurtelekom.qacloud.model.Client;
import kg.nurtelekom.qacloud.model.Directory;
import kg.nurtelekom.qacloud.model.StoredFile;
import kg.nurtelekom.qacloud.repository.DirectoryRepository;
import kg.nurtelekom.qacloud.repository.StoredFileRepository;
import kg.nurtelekom.qacloud.service.ArchiveService;
import kg.nurtelekom.qacloud.service.AccessLogService;
import kg.nurtelekom.qacloud.service.ClientService;
import kg.nurtelekom.qacloud.service.StorageService;
import kg.nurtelekom.qacloud.enums.LogAction;
import kg.nurtelekom.qacloud.exception.FileStorageException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ArchiveServiceImpl implements ArchiveService {

    private final ClientService clientService;
    private final DirectoryRepository directoryRepository;
    private final StoredFileRepository storedFileRepository;
    private final StorageService storageService;
    private final DirectoryMapper mapper;
    private final AccessLogService accessLogService;

    @Override
    @Transactional
    public Directory getOrCreateClientArchiveDirectory(Long clientId) {
        Long effectiveClientId = clientService.resolveEffectiveClientId(clientId);

        Client client = clientService.getClientEntityById(effectiveClientId);

        String archiveDirectoryName = "ARCHIVE_" + client.getClientSystemId();

        Optional<Directory> existingArchive = directoryRepository
                .findArchive(effectiveClientId);

        if (existingArchive.isPresent()) {
            return existingArchive.get();
        }

        Directory archiveDirectory = mapper.toEntity(client, archiveDirectoryName);
        archiveDirectory.setSystem(true);

        Directory created = directoryRepository.create(archiveDirectory);

        storageService.createDirectoryForClient(client, created);

        log.info("Создана архивная директория {} для клиента {}", archiveDirectoryName, client.getClientSystemId());

        return created;
    }

    @Override
    @Transactional
    public void moveFileToArchive(StoredFile file) {
        Client originalClient = file.getClient();

        Directory archiveDirectory = getOrCreateClientArchiveDirectory(originalClient.getId());

        Path archivePath = storageService.createDirectoryForClient(originalClient, archiveDirectory);
        
        String sanitizedFilename = file.getStoredFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
        Path newFilePath = archivePath.resolve(sanitizedFilename).normalize();
        
        if (!newFilePath.startsWith(archivePath)) {
            throw new FileStorageException("Обнаружен недопустимый путь к файлу");
        }

        Path currentPath = Paths.get(file.getPath()).normalize();
        storageService.moveFile(currentPath, newFilePath);

        file.setDirectory(archiveDirectory);
        file.setPath(newFilePath.toString());
        file.setDeleted(true);
        file.setDeletedAt(LocalDateTime.now());

        storedFileRepository.update(file);

        accessLogService.logAction(
                LogAction.SOFT_DELETE_FILE,
                "file_id:" + file.getId(),
                true,
                "Файл успешно перемещен в архив"
        );

        log.info("Файл {} клиента {} перемещен в архив", file.getOriginalFilename(), originalClient.getClientSystemId());
    }
}