package kg.nurtelekom.qacloud.mapper;

import kg.nurtelekom.qacloud.dto.response.UserResponse;
import kg.nurtelekom.qacloud.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .clientId(user.getClientId())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}