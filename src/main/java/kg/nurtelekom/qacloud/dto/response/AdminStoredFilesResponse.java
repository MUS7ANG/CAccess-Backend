package kg.nurtelekom.qacloud.dto.response;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AdminStoredFilesResponse {

    private Long fileId;
    private String originalFilename;
    private String storedFilename;

    private Long directoryId;
    private String directoryName;

    private Long size;
    @JsonFormat(pattern = "dd.MM.yyyy HH:mm:ss")
    private LocalDateTime uploadedAt;
}
