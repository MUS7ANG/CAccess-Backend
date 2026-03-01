package kg.nurtelekom.qacloud.model;

import kg.nurtelekom.qacloud.enums.Role;
import kg.nurtelekom.qacloud.enums.UserStatus;
import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class User {
    private Long id;
    private String username;
    private String password;
    private Role role;
    private Long clientId;
    private UserStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}