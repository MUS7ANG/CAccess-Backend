package kg.nurtelekom.qacloud.service.impl;

import kg.nurtelekom.qacloud.dto.request.ClientUpdateRequest;
import kg.nurtelekom.qacloud.dto.response.ClientFullResponse;
import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.enums.ClientStatus;
import kg.nurtelekom.qacloud.enums.LogAction;
import kg.nurtelekom.qacloud.enums.Role;
import kg.nurtelekom.qacloud.exception.BusinessException;
import kg.nurtelekom.qacloud.exception.ClientAccessViolationException;
import kg.nurtelekom.qacloud.exception.ClientNotFoundException;
import kg.nurtelekom.qacloud.mapper.ClientMapper;
import kg.nurtelekom.qacloud.model.Client;
import kg.nurtelekom.qacloud.model.StoredFile;
import kg.nurtelekom.qacloud.repository.ClientRepository;
import kg.nurtelekom.qacloud.repository.DirectoryRepository;
import kg.nurtelekom.qacloud.repository.StoredFileRepository;
import kg.nurtelekom.qacloud.repository.UserRepository;
import kg.nurtelekom.qacloud.security.AuthenticationResolver;
import kg.nurtelekom.qacloud.service.AccessLogService;
import kg.nurtelekom.qacloud.service.ClientService;
import kg.nurtelekom.qacloud.service.StorageService;
import kg.nurtelekom.qacloud.util.ApiKeyGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.nio.file.Path;
import java.util.List;

@Service
@RequiredArgsConstructor
@Validated
public class ClientServiceImpl implements ClientService {

    private final ClientRepository repository;
    private final ClientMapper mapper;
    private final AuthenticationResolver authResolver;
    private final UserRepository userRepository;
    private final StoredFileRepository storedFileRepository;
    private final DirectoryRepository directoryRepository;
    private final StorageService storageService;
    private final AccessLogService accessLogService;

    @Override
    public PageResponse<ClientFullResponse> getAllActiveClients(int page, int size, String sortBy, String sortDirection) {
        PageResponse<Client> pageResult = repository.findAllActiveClients(page, size, sortBy, sortDirection);
        return new PageResponse<>(
                mapper.toDtoList(pageResult.content()),
                pageResult.totalElements(),
                pageResult.totalPages());
    }

    @Override
    public PageResponse<ClientFullResponse> getAllDeletedClients(int page, int size, String sortBy, String sortDirection) {
        PageResponse<Client> pageResult = repository.findAllDeletedClients(page, size, sortBy, sortDirection);
        return new PageResponse<>(
                mapper.toDtoList(pageResult.content()),
                pageResult.totalElements(),
                pageResult.totalPages());
    }

    @Override
    public ClientFullResponse getClientByIdFull(Long id) {

        Client client = repository
                .findById(id)
                .orElseThrow(() -> new ClientNotFoundException("Клиент с id: %s не найден".formatted(id)));

        return mapper.toFullResponseDto(client);
    }

    @Override
    public ClientFullResponse getClientByClientSystemId(String clientSystemId) {
        if (!clientSystemId.matches("^[a-zA-Z0-9_-]+$")) {
            throw new BusinessException("Client System ID может содержать только буквы, цифры, _ и -");
        }

        Client client = getClientEntityByClientSystemId(clientSystemId);

        return mapper.toFullResponseDto(client);
    }

    @Override
    public ClientFullResponse updateClient(Long id, ClientUpdateRequest request) {
        if (request.name() == null && request.password() == null) {
            throw new BusinessException("Необходимо указать хотя бы одно поле для обновления");
        }
        
        Long effectiveClientId = resolveEffectiveClientId(id);
        Client client = getClientEntityById(effectiveClientId);

        Client clientToUpdate = mapper.fromClientUpdateToEntity(client, request);
        Client updatedClient = repository.updateClient(clientToUpdate);

        accessLogService.logAction(
                LogAction.UPDATE_CLIENT,
                "client_id:" + effectiveClientId,
                true,
                "Клиент успешно обновлен"
        );

        return mapper.toFullResponseDto(updatedClient);
    }

    @Override
    public void softDeleteClientById(Long id) {
        Long effectiveClientId = resolveEffectiveClientId(id);

        int updated = repository.deleteClient(effectiveClientId);
        if (updated == 0) {
            throw new ClientNotFoundException("Клиент с id %s не найден или уже удалён".formatted(effectiveClientId));
        }

        accessLogService.logAction(
                LogAction.DELETE_CLIENT,
                "client_id:" + effectiveClientId,
                true,
                "Клиент успешно мягко удален"
        );
    }

    @Override
    public Client getClientEntityById(Long id) {

        return repository
                .findById(id)
                .orElseThrow(() -> new ClientNotFoundException("Клиент с id %s не найден".formatted(id)));
    }

    @Override
    public Client getClientEntityByClientSystemId(String clientSystemId) {

        return repository
                .findByClientSystemId(clientSystemId)
                .orElseThrow(() -> new ClientNotFoundException("Клиент с clientSystemId: %s не найден".formatted(clientSystemId)));
    }

    @Override
    public Client getClientEntityByApiKey(String apiKey) {

        return repository
                .findByApiKey(apiKey)
                .orElseThrow(() -> new ClientNotFoundException("Клиент с API ключом '%s' не найден".formatted(apiKey)));
    }

    @Override
    public Long resolveEffectiveClientId(Long requestedClientId) {

        Role role = authResolver.getRole();
        Long currentClientId = authResolver.getClientId();

        if (Role.SUPER_ADMIN.equals(role) || Role.ADMIN.equals(role)) {
            if (requestedClientId == null) {
                throw new BusinessException("clientId обязателен для администратора");
            }
            return requestedClientId;
        }

        if (requestedClientId != null && !requestedClientId.equals(currentClientId)) {
            throw new ClientAccessViolationException("Нет доступа к хранилищу другого клиента");
        }

        return currentClientId;
    }

    @Transactional
    @Override
    public void hardDeleteBlockedClient(Long clientId) {

        try {
            Client client = repository.findById(clientId)
                    .orElseThrow(() ->
                            new ClientNotFoundException("Клиент не найден"));

            if (client.getStatus() != ClientStatus.BLOCKED) {
                throw new BusinessException(
                        "Невозможно удалить активного клиента. Сначала заблокируйте его."
                );
            }
            
            List<StoredFile> files =
                    storedFileRepository.findAllByClientIdDelete(clientId);

            for (StoredFile file : files) {
                storageService.deleteFile(Path.of(file.getPath()));
                storedFileRepository.hardDeleteById(file.getId());
            }

            userRepository.hardDeleteByClientId(clientId);

            directoryRepository.hardDeleteByClientId(clientId);

            storageService.deleteClientRootDirectory(client);

            repository.hardDeleteById(clientId);

            accessLogService.logAction(
                    LogAction.HARD_DELETE_CLIENT,
                    "client_id:" + clientId,
                    true,
                    "Клиент успешно полностью удален"
            );
        } catch (Exception e) {
            throw new ClientNotFoundException("Клиент с id %s не найден".formatted(clientId));
        }
    }

    @Override
    public PageResponse<Client> searchClients(Long id, String systemId, String name,
                                              String sortBy, String sortDirection, int page, int size) {

        if (id == null && systemId == null && (name == null || name.isBlank())) {
            throw new BusinessException(
                    "Укажите хотя бы один параметр для поиска клиента"
            );
        }

        return repository.search(id, systemId, name, sortBy, sortDirection, page, size);
    }


    @Override
    public String regenerateApiKey(String clientSystemId) {

        if (clientSystemId == null || clientSystemId.trim().isEmpty()) {
            throw new BusinessException("Client System ID не может быть пустым");
        }

        Client client = getClientEntityByClientSystemId(clientSystemId);
        String newApiKey = ApiKeyGenerator.generateApiKey();

        client.setApiKey(newApiKey);

        repository.updateClient(client);

        accessLogService.logAction(
                LogAction.REGENERATE_API_KEY,
                "client_system_id:" + clientSystemId,
                true,
                "API ключ успешно перегенерирован"
        );

        return newApiKey;
    }

    @Override
    public PageResponse<ClientFullResponse> getDeletedClients(int page, int size, String sortBy, String sortDirection) {

        PageResponse<Client> pageResult = repository.findAllDeletedClients(page, size, sortBy, sortDirection);

        return new PageResponse<>(
                mapper.toDtoList(pageResult.content()),
                pageResult.totalElements(),
                pageResult.totalPages());
    }

    @Override
    public PageResponse<ClientFullResponse> getAllClients(int page, int size, String sortBy, String sortDirection) {

        PageResponse<Client> pageResult = repository.findAllActiveClients(page, size, sortBy, sortDirection);

        return new PageResponse<>(
                mapper.toDtoList(pageResult.content()),
                pageResult.totalElements(),
                pageResult.totalPages());
    }
}
