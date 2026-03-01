package kg.nurtelekom.qacloud.mapper;

import kg.nurtelekom.qacloud.dto.request.ClientRegistrationRequest;
import kg.nurtelekom.qacloud.dto.request.ClientUpdateRequest;
import kg.nurtelekom.qacloud.dto.response.ClientFullResponse;
import kg.nurtelekom.qacloud.enums.ClientStatus;
import kg.nurtelekom.qacloud.model.Client;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ClientMapper {

    public List<ClientFullResponse> toDtoList(List<Client> clients) {

        return clients
                .stream()
                .map(
                        client -> ClientFullResponse
                                .builder()
                                .id(client.getId())
                                .clientSystemId(client.getClientSystemId())
                                .name(client.getName())
                                .storagePath(client.getStoragePath())
                                .apiKey(client.getApiKey())
                                .status(client.getStatus())
                                .createdAt(client.getCreatedAt())
                                .updatedAt(client.getUpdatedAt())
                                .deletedAt(client.getDeletedAt())
                                .build()
                )
                .toList();

    }

    public ClientFullResponse toFullResponseDto(Client client) {

        return ClientFullResponse
                .builder()
                .id(client.getId())
                .clientSystemId(client.getClientSystemId())
                .name(client.getName())
                .storagePath(client.getStoragePath())
                .apiKey(client.getApiKey())
                .status(client.getStatus())
                .createdAt(client.getCreatedAt())
                .updatedAt(client.getUpdatedAt())
                .deletedAt(client.getDeletedAt())
                .build();
    }

    public Client fromClientRequestToClient(ClientRegistrationRequest request, String storagePath) {

        return Client
                .builder()
                .clientSystemId(request.clientSystemId())
                .name(request.name())
                .storagePath(storagePath)
                .createdAt(LocalDateTime.now())
                .status(ClientStatus.ACTIVE)
                .build();
    }

    public Client fromClientUpdateToEntity(Client client, ClientUpdateRequest request) {

        if (request.name() != null && !request.name().isBlank()) {
            client.setName(request.name());
        }

        client.setUpdatedAt(LocalDateTime.now());

        return client;
    }


}
