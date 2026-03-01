package kg.nurtelekom.qacloud.service;

import kg.nurtelekom.qacloud.dto.response.DownloadedFile;
import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.dto.response.StoredFileListResponse;

public interface FileDownloadService {
    DownloadedFile loadFile(Long fileId);
    
    DownloadedFile loadFilePublic(Long fileId);

    PageResponse<StoredFileListResponse> getFiles(Long requestedClientId, int page, int size);

    PageResponse<StoredFileListResponse> getArchivedFiles(int page, int size, String clientSystemId);
}
