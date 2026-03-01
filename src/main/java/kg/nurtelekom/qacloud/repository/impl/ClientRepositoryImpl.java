package kg.nurtelekom.qacloud.repository.impl;

import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.mapper.ClientRowMapper;
import kg.nurtelekom.qacloud.model.Client;
import kg.nurtelekom.qacloud.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@SuppressWarnings("ALL")
@Repository
@RequiredArgsConstructor
public class ClientRepositoryImpl implements ClientRepository {
    private final JdbcClient jdbcClient;

    @Override
    public Optional<Client> findById(Long id) {
        return jdbcClient
                .sql("""
                        SELECT *
                        FROM qa_cloud.public.clients
                        WHERE id = :id
                        """)
                .param("id", id)
                .query(new ClientRowMapper())
                .optional();
    }

    @Override
    public Optional<Client> findByClientSystemId(String clientSystemId) {

        return jdbcClient
                .sql("""
                        SELECT *
                        FROM qa_cloud.public.clients
                        WHERE client_system_id = :client_system_id
                        """)
                .param("client_system_id", clientSystemId)
                .query(new ClientRowMapper())
                .optional();
    }

    @Override
    public PageResponse<Client> search(Long id, String systemId, String name, String sortBy, String sortDirection, int page, int size) {
        StringBuilder sql = new StringBuilder("""
            SELECT *
            FROM qa_cloud.public.clients
            WHERE deleted_at IS NULL
            """);

        if (id != null) {
            sql.append(" AND id = :id");
        }

        if (systemId != null && !systemId.isBlank()) {
            sql.append(" AND LOWER(client_system_id) LIKE LOWER(:systemId)");
        }

        if (name != null && !name.isBlank()) {
            sql.append(" AND LOWER(name) LIKE LOWER(:name)");
        }

        String direction = "desc".equalsIgnoreCase(sortDirection) ? "DESC" : "ASC";
        String validatedSortBy = validateSortField(sortBy);
        sql.append(" ORDER BY ").append(validatedSortBy).append(" ").append(direction);
        sql.append(" LIMIT :limit OFFSET :offset");

        int offset = page * size;
        var query = jdbcClient.sql(sql.toString())
                .param("limit", size)
                .param("offset", offset);

        if (id != null) {
            query = query.param("id", id);
        }

        if (systemId != null && !systemId.isBlank()) {
            query = query.param("systemId", "%" + systemId + "%");
        }

        if (name != null && !name.isBlank()) {
            query = query.param("name", "%" + name + "%");
        }

        List<Client> content = query
                .query(new ClientRowMapper())
                .list();

        StringBuilder countSql = new StringBuilder("""
            SELECT COUNT(*)
            FROM qa_cloud.public.clients
            WHERE deleted_at IS NULL
            """);

        if (id != null) {
            countSql.append(" AND id = :id");
        }

        if (systemId != null && !systemId.isBlank()) {
            countSql.append(" AND LOWER(client_system_id) LIKE LOWER(:systemId)");
        }

        if (name != null && !name.isBlank()) {
            countSql.append(" AND LOWER(name) LIKE LOWER(:name)");
        }

        var countQuery = jdbcClient.sql(countSql.toString());

        if (id != null) {
            countQuery = countQuery.param("id", id);
        }

        if (systemId != null && !systemId.isBlank()) {
            countQuery = countQuery.param("systemId", "%" + systemId + "%");
        }

        if (name != null && !name.isBlank()) {
            countQuery = countQuery.param("name", "%" + name + "%");
        }

        long totalElements = countQuery.query(Long.class).single();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new PageResponse<>(content, totalElements, totalPages);
    }

    private String validateSortField(String sortBy) {

        return switch (sortBy.toLowerCase()) {
            case "id" -> "id";
            case "name" -> "name";
            case "client_system_id", "clientsystemid" -> "client_system_id";
            case "created_at", "createdat" -> "created_at";
            case "updated_at", "updatedat" -> "updated_at";
            case "status" -> "status";
            default -> "id";
        };
    }


    @Override
    public Optional<Client> findByApiKey(String apiKey) {

        return jdbcClient
                .sql("""
                        SELECT *
                        FROM qa_cloud.public.clients
                        WHERE api_key = :api_key
                        AND status != 'BLOCKED'
                        AND deleted_at IS NULL
                        """)
                .param("api_key", apiKey)
                .query(new ClientRowMapper())
                .optional();
    }

    @Override
    public PageResponse<Client> findAllActiveClients(int page, int size, String sortBy, String sortDirection) {
        int offset = page * size;
        String direction = "desc".equalsIgnoreCase(sortDirection) ? "DESC" : "ASC";
        
        String validatedSortBy = validateSortField(sortBy);

        String sql = String.format("""
                SELECT * 
                FROM qa_cloud.public.clients
                WHERE status = 'ACTIVE'
                ORDER BY %s %s
                LIMIT :limit OFFSET :offset
                """, validatedSortBy, direction);

        List<Client> content = jdbcClient
                .sql(sql)
                .param("limit", size)
                .param("offset", offset)
                .query(new ClientRowMapper())
                .list();

        long totalElements = jdbcClient
                .sql("""
                        SELECT COUNT(*)
                        FROM qa_cloud.public.clients
                        WHERE status = 'ACTIVE'
                        """)
                .query(Long.class)
                .single();

        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new PageResponse<>(content, totalElements, totalPages);
    }

    @Override
    public boolean existsByClientSystemId(String clientSystemId) {

        return jdbcClient
                .sql("""
                        SELECT COUNT(1) 
                        FROM qa_cloud.public.clients 
                        WHERE client_system_id = :client_system_id""")
                .param("client_system_id", clientSystemId)
                .query(Long.class)
                .single() > 0;
    }

    @Override
    public Long createClient(Client client) {

        return jdbcClient
                .sql("""
                        INSERT INTO qa_cloud.public.clients
                        (client_system_id, created_at, name, api_key, status, storage_path)
                        VALUES
                        (:client_system_id, :created_at, :name, :api_key, :status, :storage_path)
                        RETURNING id
                        """)
                .param("client_system_id", client.getClientSystemId())
                .param("created_at", LocalDateTime.now())
                .param("name", client.getName())
                .param("api_key", client.getApiKey())
                .param("status", client.getStatus().name())
                .param("storage_path", client.getStoragePath())
                .query(Long.class)
                .single();
    }

    @Override
    public Client updateClient(Client client) {

        return jdbcClient
                .sql("""
                        UPDATE qa_cloud.public.clients
                        SET 
                            client_system_id   = :client_system_id,
                            name        = :name,
                            api_key     = :api_key,
                            status      = :status,
                            storage_path = :storage_path,
                            updated_at  = :updated_at
                        WHERE id = :id
                        RETURNING *
                        """)
                .param("id", client.getId())
                .param("client_system_id", client.getClientSystemId())
                .param("name", client.getName())
                .param("api_key", client.getApiKey())
                .param("status", client.getStatus().name())
                .param("storage_path", client.getStoragePath())
                .param("updated_at", LocalDateTime.now())
                .query(new ClientRowMapper())
                .single();
    }


    @Override
    public int deleteClient(Long id) {

        return jdbcClient
                .sql("""
                           UPDATE qa_cloud.public.clients
                           SET status = 'BLOCKED',
                               deleted_at = :deleted_at
                           WHERE id = :id
                             AND deleted_at IS NULL
                        """)
                .param("id", id)
                .param("deleted_at", LocalDateTime.now())
                .update();
    }

    @Override
    public void hardDeleteById(Long clientId) {

        jdbcClient.sql("""
                            DELETE FROM clients
                            WHERE id = :id
                        """)
                .param("id", clientId)
                .update();
    }

    @Override
    public PageResponse<Client> findAllDeletedClients(int page, int size, String sortBy, String sortDirection) {
        int offset = page * size;
        String direction = "desc".equalsIgnoreCase(sortDirection) ? "DESC" : "ASC";
        
        String validatedSortBy = validateSortField(sortBy);

        String sql = String.format("""
                SELECT * 
                FROM qa_cloud.public.clients
                WHERE status = 'BLOCKED'
                ORDER BY %s %s
                LIMIT :limit OFFSET :offset
                """, validatedSortBy, direction);

        List<Client> content = jdbcClient
                .sql(sql)
                .param("limit", size)
                .param("offset", offset)
                .query(new ClientRowMapper())
                .list();

        long totalElements = jdbcClient
                .sql("""
                        SELECT COUNT(*)
                        FROM qa_cloud.public.clients
                        WHERE status = 'BLOCKED'
                        """)
                .query(Long.class)
                .single();

        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new PageResponse<>(content, totalElements, totalPages);
    }

}
