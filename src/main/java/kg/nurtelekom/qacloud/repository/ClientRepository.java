package kg.nurtelekom.qacloud.repository;

import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.model.Client;

import java.util.Optional;

public interface ClientRepository {
    Optional<Client> findById(Long id);

    Optional<Client> findByClientSystemId(String clientSystemId);

    PageResponse<Client> search(Long id, String systemId, String name, String sortBy, String sortDirection, int page, int size);

    Optional<Client> findByApiKey(String apiKey);

    PageResponse<Client> findAllActiveClients(int page, int size, String sortBy, String sortDirection);

    boolean existsByClientSystemId(String clientSystemId);

    Long createClient(Client client);

    Client updateClient(Client client);

    int deleteClient(Long id);

    void hardDeleteById(Long clientId);

    PageResponse<Client> findAllDeletedClients(int page, int size, String sortBy, String sortDirection);
}
