package kg.nurtelekom.qacloud.service.impl;

import jakarta.annotation.PostConstruct;
import kg.nurtelekom.qacloud.exception.FileStorageException;
import kg.nurtelekom.qacloud.model.Client;
import kg.nurtelekom.qacloud.model.Directory;
import kg.nurtelekom.qacloud.service.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
@Slf4j
public class StorageServiceImpl implements StorageService {

    @Value("${qa.storage.root}")
    private String storageRoot;

    @PostConstruct
    public void logStorageRoot() {
        log.warn("STORAGE ROOT = {}", storageRoot);
    }

    @Override
    public Path createClientDirectory(String clientSystemId) {
        Path storageRootPath = Paths.get(storageRoot).normalize();
        Path clientPath = storageRootPath.resolve(clientSystemId).normalize();
        
        if (!clientPath.startsWith(storageRootPath)) {
            throw new FileStorageException("Обнаружена попытка атаки путей");
        }
        
        createDirectories(clientPath);
        log.info("Создана директория клиента: {}", clientPath);
        return clientPath;
    }

    @Override
    public Path createDirectoryForClient(Client client, Directory directory) {

        Path path = Paths.get(storageRoot, client.getClientSystemId(), directory.getName()).normalize();
        Path rootPath = Paths.get(storageRoot, client.getClientSystemId()).normalize();
        
        if (!path.startsWith(rootPath)) {
            throw new FileStorageException("Недопустимый путь к директории");
        }
        
        createDirectories(path);
        log.debug("Создана папка в хранилище клиента: {}", path);
        return path;
    }

    @Override
    public void saveFile(MultipartFile file, Path target) {
        try {
            Files.createDirectories(target.getParent());
            file.transferTo(target);

            if (!Files.exists(target)) {
                throw new FileStorageException("Файл не был сохранён физически: " + target);
            }
        } catch (IOException e) {
            throw new FileStorageException("Ошибка при сохранении файла на диск: " + target, e);
        }
    }

    @Override
    public void moveFile(Path source, Path target) {
        try {
            Files.createDirectories(target.getParent());
            Files.move(source, target);
        } catch (IOException e) {
            throw new FileStorageException("Ошибка при перемещении файла с " + source + " в " + target, e);
        }
    }

    @Override
    public boolean directoryExists(Path path) {

        return Files.exists(path) && Files.isDirectory(path);
    }

    public void createDirectories(Path path) {
        try {
            Files.createDirectories(path);
        } catch (IOException e) {
            throw new FileStorageException("Не удалось создать директорию: " + path, e);
        }
    }

    @Override
    public void deleteClientRootDirectory(Client client) {
        Path rootPath = Path.of(client.getStoragePath());

        try {
            if (Files.exists(rootPath)) {
                try (var paths = Files.walk(rootPath)) {
                    paths.sorted(Comparator.reverseOrder())
                         .forEach(path -> {
                             try {
                                 Files.deleteIfExists(path);
                             } catch (IOException e) {
                                 log.error("Ошибка удаления: {}", path, e);
                             }
                         });
                }
            }
        } catch (IOException e) {
            throw new FileStorageException("Ошибка удаления директории клиента", e);
        }
    }

    @Override
    public void deleteFile(Path path) {
        try {
            if (Files.exists(path)) {
                Files.delete(path);
            }
        } catch (IOException e) {
            throw new FileStorageException("Ошибка удаления файла: " + path, e);
        }
    }
}
