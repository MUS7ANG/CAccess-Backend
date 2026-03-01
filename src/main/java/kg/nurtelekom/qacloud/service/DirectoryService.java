package kg.nurtelekom.qacloud.service;

import kg.nurtelekom.qacloud.dto.response.DirectoryResponse;
import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.model.Directory;

public interface DirectoryService {

    DirectoryResponse createMyDirectory(String name);

    DirectoryResponse createDirectoryForClient(String name, Long clientId);

    Directory getUploadTargetDirectory(String name, Long clientId);

    PageResponse<DirectoryResponse> getMyDirectories(int page, int size);

    PageResponse<DirectoryResponse> getDirectoriesByClientId(Long clientId, int page, int size);

    void delete(String name, Long clientId);

    PageResponse<DirectoryResponse> getAllDirectories(int page, int size);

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
            Long directoryId,
            String name,
            int page,
            int size
    );
}

