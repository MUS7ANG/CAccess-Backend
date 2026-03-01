package kg.nurtelekom.qacloud.service;

import kg.nurtelekom.qacloud.dto.response.AdminStoredFilesResponse;
import kg.nurtelekom.qacloud.dto.response.PageResponse;

public interface AdminFileService {
    PageResponse<AdminStoredFilesResponse> getAllFiles(int page, int size, String sortBy, String sortDirection);
    PageResponse<AdminStoredFilesResponse> getAllDeletedFiles(int page, int size, String sortBy, String sortDirection);
    PageResponse<AdminStoredFilesResponse> getClientDeletedFiles(Long clientId, int page, int size);
}
