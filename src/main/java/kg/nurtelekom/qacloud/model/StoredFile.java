package kg.nurtelekom.qacloud.model;

import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class StoredFile {
    private Long id;

    private Client client;

    private Directory directory;

    private String originalFilename;
    private String storedFilename;
    private String contentType;

    private Long size;

    private String path;

    private boolean isDeleted;
    private LocalDateTime deletedAt;
    private LocalDateTime uploadedAt;
}

