package kg.nurtelekom.qacloud.service;

import kg.nurtelekom.qacloud.model.Directory;
import kg.nurtelekom.qacloud.model.StoredFile;

public interface ArchiveService {

    Directory getOrCreateClientArchiveDirectory(Long clientId);

    void moveFileToArchive(StoredFile file);
}