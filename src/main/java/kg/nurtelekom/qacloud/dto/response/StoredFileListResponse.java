package kg.nurtelekom.qacloud.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import kg.nurtelekom.qacloud.model.Directory;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record StoredFileListResponse(
        Long id,
        String originalFilename,
        Long size,

        @JsonFormat(pattern = "dd.MM.yyyy HH:mm:ss")
        LocalDateTime uploadedAt,
        Long directoryId,
        String directoryName
) {
}
