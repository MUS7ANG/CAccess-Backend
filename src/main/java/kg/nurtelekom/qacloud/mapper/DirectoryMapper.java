package kg.nurtelekom.qacloud.mapper;

import kg.nurtelekom.qacloud.dto.response.DirectoryResponse;
import kg.nurtelekom.qacloud.model.Client;
import kg.nurtelekom.qacloud.model.Directory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DirectoryMapper {

    public Directory toEntity(Client client, String name) {

        return Directory
                .builder()
                .clientId(client.getId())
                .name(name)
                .isSystem(false)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .build();
    }

    public DirectoryResponse toResponse(Directory directory) {

        return DirectoryResponse
                .builder()
                .id(directory.getId())
                .clientId(directory.getClientId())
                .name(directory.getName())
                .createdAt(directory.getCreatedAt())
                .build();
    }

    public List<DirectoryResponse> toResponseList(List<Directory> directories) {

        return directories
                .stream()
                .map(directory -> DirectoryResponse
                        .builder()
                        .id(directory.getId())
                        .clientId(directory.getClientId())
                        .name(directory.getName())
                        .createdAt(directory.getCreatedAt())
                        .build())
                .toList();
    }
}
