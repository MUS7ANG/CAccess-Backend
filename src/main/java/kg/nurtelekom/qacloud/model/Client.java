package kg.nurtelekom.qacloud.model;

import kg.nurtelekom.qacloud.enums.ClientStatus;
import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Client {

    private Long id;
    private String clientSystemId;
    private String name;
    private String storagePath;
    private String apiKey;
    private ClientStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
