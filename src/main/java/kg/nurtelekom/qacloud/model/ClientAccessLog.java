package kg.nurtelekom.qacloud.model;

import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ClientAccessLog {

    private Long id;
    private Long clientId;
    private Long userId;
    private String username;
    
    private String action;
    private String resource;
    private String ipAddress;
    private boolean success;
    private String message;

    private LocalDateTime createdAt;
}
