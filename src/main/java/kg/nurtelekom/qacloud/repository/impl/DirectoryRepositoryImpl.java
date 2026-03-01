package kg.nurtelekom.qacloud.repository.impl;

import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.mapper.DirectoryRowMapper;
import kg.nurtelekom.qacloud.model.Directory;
import kg.nurtelekom.qacloud.repository.DirectoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DirectoryRepositoryImpl implements DirectoryRepository {
    private final JdbcClient jdbc;

    @Override
    public Directory create(Directory directory) {

        return jdbc.sql("""
                            insert into qa_cloud.public.directories (client_id, name, system, deleted, created_at)
                            values (:clientId, :name, :system, false, :createdAt)
                            returning *
                        """)
                .param("clientId", directory.getClientId())
                .param("name", directory.getName())
                .param("system", directory.isSystem())
                .param("createdAt", directory.getCreatedAt())
                .query(Directory.class)
                .single();
    }

    @Override
    public PageResponse<Directory> findAllByClient(Long clientId, int page, int size) {

        int offset = page * size;

        List<Directory> content = jdbc.sql("""
                            SELECT *
                            FROM qa_cloud.public.directories
                            WHERE client_id = :clientId
                              AND deleted = false
                              AND system = false
                            ORDER BY created_at
                            LIMIT :limit OFFSET :offset
                        """)
                .param("clientId", clientId)
                .param("limit", size)
                .param("offset", offset)
                .query(Directory.class)
                .list();

        long totalElements = jdbc.sql("""
                            SELECT COUNT(*)
                            FROM qa_cloud.public.directories
                            WHERE client_id = :clientId
                              AND deleted = false
                              AND system = false
                        """)
                .param("clientId", clientId)
                .query(Long.class)
                .single();

        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new PageResponse<>(content, totalElements, totalPages);

    }

    @Override
    public Optional<Directory> findByNameAndClient(String name, Long clientId) {

        return jdbc.sql("""
                            select *
                            from qa_cloud.public.directories
                            where LOWER(name) = LOWER(:name)
                              and client_id = :clientId
                              and deleted = false
                        """)
                .param("name", name)
                .param("clientId", clientId)
                .query(Directory.class)
                .optional();
    }

    @Override
    public int softDeleteByNameAndClient(String name, Long clientId) {

        return jdbc.sql("""
                            update qa_cloud.public.directories
                            set deleted = true
                            where LOWER(name) = LOWER(:name)
                              and client_id = :clientId
                              and system = false
                        """)
                .param("name", name)
                .param("clientId", clientId)
                .update();
    }

    @Override
    public Optional<Directory> findArchive(Long clientId) {

        return jdbc.sql("""
                            select *
                            from qa_cloud.public.directories
                            where client_id = :clientId
                              and system = true
                              and deleted = false
                        """)
                .param("clientId", clientId)
                .query(Directory.class)
                .optional();
    }

    @Override
    public PageResponse<Directory> findAllDirectories(int page, int size) {

        int offset = page * size;

        List<Directory> content = jdbc
                .sql("""
                        SELECT d.*, c.id AS client_id, c.name AS client_name
                        FROM qa_cloud.public.directories d
                        LEFT JOIN qa_cloud.public.clients c ON d.client_id = c.id
                        WHERE d.deleted = false
                        ORDER BY d.created_at DESC
                        LIMIT :limit OFFSET :offset
                        """)
                .param("limit", size)
                .param("offset", offset)
                .query(new DirectoryRowMapper())
                .list();

        long totalElements = jdbc.sql("""
                        SELECT COUNT(*)
                        FROM qa_cloud.public.directories
                        WHERE deleted = false
                        """)
                .query(Long.class)
                .single();

        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new PageResponse<>(content, totalElements, totalPages);
    }

    @Override
    public void hardDeleteByClientId(Long clientId) {
        jdbc.sql("""
                            DELETE FROM qa_cloud.public.directories
                            WHERE client_id = :client_id
                        """)
                .param("client_id", clientId)
                .update();
    }

    @Override
    public PageResponse<Directory> searchDirectoriesForAdmin(Long directoryId, String name, Long clientId, String sortBy, String sortDirection, int page, int size) {
        StringBuilder sql = new StringBuilder("""
                SELECT *
                FROM qa_cloud.public.directories
                WHERE deleted = false
                """);

        if (directoryId != null) {
            sql.append(" AND id = :directoryId");
        }

        if (name != null && !name.isBlank()) {
            sql.append(" AND LOWER(name) LIKE LOWER(:name)");
        }

        if (clientId != null) {
            sql.append(" AND client_id = :clientId");
        }

        String validatedSortBy = validateDirectorySortField(sortBy);
        String direction = "desc".equalsIgnoreCase(sortDirection) ? "DESC" : "ASC";
        sql.append(String.format(" ORDER BY %s %s LIMIT :limit OFFSET :offset", validatedSortBy, direction));

        int offset = page * size;
        var query = jdbc.sql(sql.toString())
                .param("limit", size)
                .param("offset", offset);

        if (directoryId != null) {
            query = query.param("directoryId", directoryId);
        }

        if (name != null && !name.isBlank()) {
            query = query.param("name", "%" + name + "%");
        }

        if (clientId != null) {
            query = query.param("clientId", clientId);
        }

        List<Directory> content = query
                .query(Directory.class)
                .list();

        StringBuilder countSql = new StringBuilder("""
                SELECT COUNT(*)
                FROM qa_cloud.public.directories
                WHERE deleted = false
                """);

        if (directoryId != null) {
            countSql.append(" AND id = :directoryId");
        }

        if (name != null && !name.isBlank()) {
            countSql.append(" AND LOWER(name) LIKE LOWER(:name)");
        }

        if (clientId != null) {
            countSql.append(" AND client_id = :clientId");
        }

        var countQuery = jdbc.sql(countSql.toString());

        if (directoryId != null) {
            countQuery = countQuery.param("directoryId", directoryId);
        }

        if (name != null && !name.isBlank()) {
            countQuery = countQuery.param("name", "%" + name + "%");
        }

        if (clientId != null) {
            countQuery = countQuery.param("clientId", clientId);
        }

        long totalElements = countQuery.query(Long.class).single();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new PageResponse<>(content, totalElements, totalPages);
    }

    private String validateDirectorySortField(String sortBy) {
        return switch (sortBy.toLowerCase()) {
            case "name" -> "name";
            case "client_id", "clientid" -> "client_id";
            case "created_at", "createdat" -> "created_at";
            case "system" -> "system";
            default -> "id";
        };
    }

    @Override
    public PageResponse<Directory> searchMyDirectories(Long clientId, Long directoryId, String name, int page, int size) {
        StringBuilder sql = new StringBuilder("""
                SELECT *
                FROM qa_cloud.public.directories
                WHERE deleted = false
                  AND client_id = :clientId
                """);

        if (directoryId != null) {
            sql.append(" AND id = :directoryId");
        }

        if (name != null && !name.isBlank()) {
            sql.append(" AND LOWER(name) LIKE LOWER(:name)");
        }

        sql.append(" ORDER BY created_at DESC LIMIT :limit OFFSET :offset");

        int offset = page * size;
        var query = jdbc.sql(sql.toString())
                .param("clientId", clientId)
                .param("limit", size)
                .param("offset", offset);

        if (directoryId != null) {
            query = query.param("directoryId", directoryId);
        }

        if (name != null && !name.isBlank()) {
            query = query.param("name", "%" + name + "%");
        }

        List<Directory> content = query
                .query(Directory.class)
                .list();

        StringBuilder countSql = new StringBuilder("""
                SELECT COUNT(*)
                FROM qa_cloud.public.directories
                WHERE deleted = false
                  AND client_id = :clientId
                """);

        if (directoryId != null) {
            countSql.append(" AND id = :directoryId");
        }

        if (name != null && !name.isBlank()) {
            countSql.append(" AND LOWER(name) LIKE LOWER(:name)");
        }

        var countQuery = jdbc.sql(countSql.toString())
                .param("clientId", clientId);

        if (directoryId != null) {
            countQuery = countQuery.param("directoryId", directoryId);
        }

        if (name != null && !name.isBlank()) {
            countQuery = countQuery.param("name", "%" + name + "%");
        }

        long totalElements = countQuery.query(Long.class).single();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new PageResponse<>(content, totalElements, totalPages);
    }
}
