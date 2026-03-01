package kg.nurtelekom.qacloud.service;

import kg.nurtelekom.qacloud.model.Client;
import kg.nurtelekom.qacloud.model.Directory;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;

public interface StorageService {
    Path createClientDirectory(String clientSystemId);

    Path createDirectoryForClient(Client client, Directory directory);

    void saveFile(MultipartFile file, Path target);

    void moveFile(Path source, Path target);

    boolean directoryExists(Path path);

    void createDirectories(Path path);
    void deleteClientRootDirectory(Client client);
    void deleteFile(Path path);

}
