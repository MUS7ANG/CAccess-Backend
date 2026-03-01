package kg.nurtelekom.qacloud.service;

import kg.nurtelekom.qacloud.dto.request.ClientUpdateRequest;
import kg.nurtelekom.qacloud.dto.response.ClientFullResponse;
import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.model.Client;

public interface ClientService {
    PageResponse<ClientFullResponse> getAllActiveClients(int page, int size, String sortBy, String sortDirection);

    PageResponse<ClientFullResponse> getAllDeletedClients(int page, int size, String sortBy, String sortDirection);

    ClientFullResponse getClientByIdFull(Long id);

    ClientFullResponse getClientByClientSystemId(String clientSystemId);

    ClientFullResponse updateClient(Long id, ClientUpdateRequest request);

    void softDeleteClientById(Long id);

    Client getClientEntityById(Long id);

    Client getClientEntityByClientSystemId(String clientSystemId);

    Client getClientEntityByApiKey(String apiKey);

    String regenerateApiKey(String clientSystemId);

    Long resolveEffectiveClientId(Long requestedClientId);

    void hardDeleteBlockedClient(Long clientId);

    PageResponse<Client> searchClients(Long id, String systemId, String name, String sortBy, String sortDirection, int page, int size);

    PageResponse<ClientFullResponse> getDeletedClients(int page, int size, String sortBy, String sortDirection);

    PageResponse<ClientFullResponse> getAllClients(int page, int size, String sortBy, String sortDirection);

}
