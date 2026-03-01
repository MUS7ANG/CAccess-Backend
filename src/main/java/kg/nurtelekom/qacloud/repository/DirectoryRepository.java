package kg.nurtelekom.qacloud.repository;

import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.model.Directory;

import java.util.Optional;

public interface DirectoryRepository {
    Directory create(Directory directory);

    PageResponse<Directory> findAllByClient(Long clientId, int page, int size);

    Optional<Directory> findByNameAndClient(String name, Long clientId);

    int softDeleteByNameAndClient(String name, Long clientId);

    Optional<Directory> findArchive(Long clientId);

    PageResponse<Directory> findAllDirectories(int page, int size);

    void hardDeleteByClientId(Long clientId);

    PageResponse<Directory> searchDirectoriesForAdmin(
            Long directoryId,
            String name,
            Long clientId,
            String sortBy,
            String sortDirection,
            int page,
            int size
    );

    PageResponse<Directory> searchMyDirectories(
            Long clientId,
            Long directoryId,
            String name,
            int page,
            int size
    );
}
