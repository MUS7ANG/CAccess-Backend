package kg.nurtelekom.qacloud.repository;

import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.dto.response.StoredFileListResponse;
import kg.nurtelekom.qacloud.model.StoredFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StoredFileRepository {
    StoredFile create(StoredFile file);

    Optional<StoredFile> findById(Long id);

    PageResponse<StoredFileListResponse> findAllByClientId(Long effectiveClientId, int page, int size);

    void update(StoredFile file);

    List<StoredFile> findAllByClientIdDelete(Long clientId);

    PageResponse<StoredFile> findAllFilesForAdmin(int page, int size, String sortBy, String sortDirection);

    PageResponse<StoredFile> findArchivedFiles(int page, int size, String clientSystemId);

    void hardDeleteById(Long id);
    PageResponse<StoredFile> searchFilesForAdmin(
            Long fileId,
            String filename,
            LocalDate dateFrom,
            LocalDate dateTo,
            String sortBy,
            String sortDirection,
            int page,
            int size
    );

    PageResponse<StoredFile> findAllDeletedFilesForAdmin(int page, int size, String sortBy, String sortDirection);
    
    PageResponse<StoredFile> findDeletedFilesByClientId(Long clientId, int page, int size);
}
