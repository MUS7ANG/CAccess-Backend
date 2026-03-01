package kg.nurtelekom.qacloud.mapper;

import kg.nurtelekom.qacloud.dto.response.StoredFileListResponse;
import kg.nurtelekom.qacloud.dto.response.StoredFileUploadResponse;
import kg.nurtelekom.qacloud.model.StoredFile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StoredFileMapper {

    public StoredFileUploadResponse toDto(StoredFile storedFile) {
        return StoredFileUploadResponse.builder()
                .id(storedFile.getId())
                .path(storedFile.getPath())
                .size(storedFile.getSize())
                .clientId(storedFile.getClient().getId())
                .originalFilename(storedFile.getOriginalFilename())
                .contentType(storedFile.getContentType())
                .downloadUrl("http://localhost:8080/api/v1/downloads/public/" + storedFile.getId())
                .uploadedAt(storedFile.getUploadedAt())
                .build();
    }

    public List<StoredFileListResponse> fromEntityListToDto(List<StoredFile> storedFileList) {
        return storedFileList.stream()
                .map(file ->
                        StoredFileListResponse
                                .builder()
                                .id(file.getId())
                                .originalFilename(file.getOriginalFilename())
                                .size(file.getSize())
                                .uploadedAt(file.getUploadedAt())
                                .directoryName(file.getDirectory().getName())
                                .directoryId(file.getDirectory().getId())
                                .build())
                .toList();
    }
}
