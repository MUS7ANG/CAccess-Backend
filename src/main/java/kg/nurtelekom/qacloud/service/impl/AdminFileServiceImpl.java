package kg.nurtelekom.qacloud.service.impl;

import kg.nurtelekom.qacloud.dto.response.AdminStoredFilesResponse;
import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.model.StoredFile;
import kg.nurtelekom.qacloud.repository.StoredFileRepository;
import kg.nurtelekom.qacloud.service.AdminFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminFileServiceImpl implements AdminFileService {
    private final StoredFileRepository repository;

    @Override
    public PageResponse<AdminStoredFilesResponse> getAllFiles(int page, int size, String sortBy, String sortDirection) {
        return mapToPageResponse(repository.findAllFilesForAdmin(page, size, sortBy, sortDirection));
    }

    @Override
    public PageResponse<AdminStoredFilesResponse> getAllDeletedFiles(int page, int size, String sortBy, String sortDirection) {
        return mapToPageResponse(repository.findAllDeletedFilesForAdmin(page, size, sortBy, sortDirection));
    }

    @Override
    public PageResponse<AdminStoredFilesResponse> getClientDeletedFiles(Long clientId, int page, int size) {
        return mapToPageResponse(repository.findDeletedFilesByClientId(clientId, page, size));
    }

    private PageResponse<AdminStoredFilesResponse> mapToPageResponse(PageResponse<StoredFile> pageResult) {
        List<AdminStoredFilesResponse> mapped = pageResult.content()
                .stream()
                .map(f -> new AdminStoredFilesResponse(
                        f.getId(),
                        f.getOriginalFilename(),
                        f.getStoredFilename(),
                        f.getDirectory().getId(),
                        f.getDirectory().getName(),
                        f.getSize(),
                        f.getUploadedAt()
                ))
                .toList();

        return new PageResponse<>(
                mapped,
                pageResult.totalElements(),
                pageResult.totalPages()
        );
    }
}
