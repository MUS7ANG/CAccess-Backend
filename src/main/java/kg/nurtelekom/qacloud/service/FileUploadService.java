package kg.nurtelekom.qacloud.service;

import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.dto.response.StoredFileUploadResponse;
import kg.nurtelekom.qacloud.model.StoredFile;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

public interface FileUploadService {
    StoredFileUploadResponse uploadSingle(MultipartFile file, Long clientId,
                                          String directoryName);

    List<StoredFileUploadResponse> uploadMany(List<MultipartFile> files,
                                              Long clientId, String directoryName);

    StoredFile getFileById(Long fileId);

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

    void hardDeleteFile(Long fileId);
}
