package kg.nurtelekom.qacloud.factory;

import kg.nurtelekom.qacloud.model.Client;
import kg.nurtelekom.qacloud.model.Directory;
import kg.nurtelekom.qacloud.model.StoredFile;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Component
public class StoredFileFactory {

    public StoredFile createStoredFile(
            MultipartFile file,
            Client client,
            Directory directory,
            String fullPath,
            String storedFilename
    ) {
        StoredFile entity = new StoredFile();
        entity.setClient(client);
        entity.setDirectory(directory);
        entity.setOriginalFilename(file.getOriginalFilename());
        entity.setStoredFilename(storedFilename);
        entity.setContentType(file.getContentType());
        entity.setSize(file.getSize());
        entity.setPath(fullPath);
        entity.setDeleted(false);
        entity.setUploadedAt(LocalDateTime.now());

        return entity;
    }
}