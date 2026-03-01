package kg.nurtelekom.qacloud.model;

import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Directory {

    private Long id;

    private Long clientId;

    private String name;

    private boolean isSystem;

    private boolean isDeleted;

    private LocalDateTime createdAt;
}

