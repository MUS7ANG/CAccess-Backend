package kg.nurtelekom.qacloud.dto.response;

import org.springframework.core.io.FileSystemResource;

public record DownloadedFile(
        FileSystemResource resource,
        StoredFileUploadResponse storedFile,
        long length
) {
}
