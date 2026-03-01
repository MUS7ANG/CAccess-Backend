package kg.nurtelekom.qacloud.repository.impl;

import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.dto.response.StoredFileListResponse;
import kg.nurtelekom.qacloud.mapper.StoredFileRowMapper;
import kg.nurtelekom.qacloud.mapper.StoredFileWithDirectoryRowMapper;
import kg.nurtelekom.qacloud.model.StoredFile;
import kg.nurtelekom.qacloud.repository.StoredFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class StoredFileRepositoryImpl implements StoredFileRepository {
    private final JdbcClient jdbc;

    @Override
    public StoredFile create(StoredFile file) {

        return jdbc
                .sql("""
                                INSERT INTO qa_cloud.public.stored_files
                                (client_id, directory_id, original_filename, stored_filename, content_type, size, path, uploaded_at, deleted)
                                VALUES (:client_id, :directory_id, :original_filename, :stored_filename,
                                        :content_type, :size, :path, :uploaded_at, false)
                                RETURNING *
                        """)
                .param("client_id", file.getClient().getId())
                .param("directory_id", file.getDirectory().getId())
                .param("original_filename", file.getOriginalFilename())
                .param("stored_filename", file.getStoredFilename())
                .param("content_type", file.getContentType())
                .param("size", file.getSize())
                .param("path", file.getPath())
                .param("uploaded_at", file.getUploadedAt())
                .query(StoredFile.class)
                .single();
    }

    @Override
    public Optional<StoredFile> findById(Long id) {

        return jdbc
                .sql("""
                        SELECT
                            sf.id,
                            sf.original_filename,
                            sf.stored_filename,
                            sf.content_type,
                            sf.size,
                            sf.path,
                            sf.deleted,
                            sf.deleted_at,
                            sf.uploaded_at,
                        
                            c.id        AS c_id,
                            c.client_system_id AS c_client_system_id,
                            c.name      AS c_name,
                            c.storage_path,
                            c.status,
                            c.created_at,
                            c.updated_at,
                            c.deleted_at AS c_deleted_at
                        
                        FROM qa_cloud.public.stored_files sf
                        JOIN qa_cloud.public.clients c ON sf.client_id = c.id
                        WHERE sf.id = :id
                        """)
                .param("id", id)
                .query(new StoredFileRowMapper())
                .optional();
    }


    @Override
    public PageResponse<StoredFileListResponse> findAllByClientId(Long effectiveClientId, int page, int size) {
        int offset = page * size;

        List<StoredFileListResponse> content = jdbc
                .sql("""
                        SELECT
                            sf.id,
                            sf.original_filename as "originalFilename",
                            sf.size,
                            sf.uploaded_at as "uploadedAt",
                            sf.directory_id as "directoryId",
                            d.name as "directoryName"
                        FROM qa_cloud.public.stored_files sf
                        LEFT JOIN qa_cloud.public.directories d ON sf.directory_id = d.id
                        WHERE sf.client_id = :client_id AND sf.deleted = false
                        ORDER BY sf.uploaded_at DESC
                        LIMIT :limit OFFSET :offset
                        """)
                .param("client_id", effectiveClientId)
                .param("limit", size)
                .param("offset", offset)
                .query(StoredFileListResponse.class)
                .list();

        long totalElements = jdbc
                .sql("""
                        SELECT COUNT(*)
                        FROM qa_cloud.public.stored_files
                        WHERE deleted = false
                        AND client_id = :client_id
                        """)
                .param("client_id", effectiveClientId)
                .query(Long.class)
                .single();

        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new PageResponse<>(content, totalElements, totalPages);
    }

    @Override
    public void update(StoredFile file) {

        jdbc.sql("""
                        UPDATE qa_cloud.public.stored_files
                        SET
                            directory_id = :directoryId,
                            path = :path,
                            deleted = :isDeleted,
                            deleted_at = :deletedAt
                        WHERE id = :id
                        """)
                .param("id", file.getId())
                .param("directoryId", file.getDirectory().getId())
                .param("path", file.getPath())
                .param("isDeleted", file.isDeleted())
                .param("deletedAt", file.getDeletedAt())
                .update();
    }

    @Override
    public List<StoredFile> findAllByClientIdDelete(Long clientId) {
        return jdbc.sql("""
                        SELECT *
                        FROM qa_cloud.public.stored_files
                        WHERE client_id = :client_id
                        """)
                .param("client_id", clientId)
                .query(StoredFile.class)
                .list();
    }

    @Override
    public void hardDeleteById(Long id) {
        jdbc.sql("""
                        DELETE FROM qa_cloud.public.stored_files
                        WHERE id = :id
                        """)
                .param("id", id)
                .update();
    }

    @Override
    public PageResponse<StoredFile> searchFilesForAdmin(Long fileId, String filename, LocalDate dateFrom, LocalDate dateTo,
                                                        String sortBy,
                                                        String sortDirection, int page, int size) {
        StringBuilder sql = new StringBuilder("""
                SELECT sf.id, sf.original_filename, sf.stored_filename, sf.content_type,
                       sf.size, sf.path, sf.uploaded_at, sf.deleted, sf.deleted_at,
                       d.id AS d_id, d.client_id AS d_client_id, d.name AS d_name,
                       d.system AS d_is_system, d.deleted AS d_is_deleted
                FROM qa_cloud.public.stored_files sf
                JOIN qa_cloud.public.directories d ON sf.directory_id = d.id
                WHERE sf.deleted = false
                """);

        String dataQuery = buildSearchQuery(sql, fileId, filename, dateFrom, dateTo, sortBy, sortDirection) + " LIMIT :limit OFFSET :offset";

        int offset = page * size;
        var query = jdbc.sql(dataQuery)
                .param("limit", size)
                .param("offset", offset);

        List<StoredFile> content = applySearchParams(query, fileId, filename, dateFrom, dateTo)
                .query(new StoredFileWithDirectoryRowMapper())
                .list();

        // Count query
        StringBuilder countSql = new StringBuilder("""
                SELECT COUNT(*)
                FROM qa_cloud.public.stored_files sf
                JOIN qa_cloud.public.directories d ON sf.directory_id = d.id
                WHERE sf.deleted = false
                """);

        if (fileId != null) countSql.append(" AND sf.id = :fileId");
        if (filename != null && !filename.isBlank())
            countSql.append(" AND LOWER(sf.original_filename) LIKE LOWER(:filename)");
        if (dateFrom != null) countSql.append(" AND sf.uploaded_at >= :dateFrom");
        if (dateTo != null) countSql.append(" AND sf.uploaded_at <= :dateTo");

        var countQuery = jdbc.sql(countSql.toString());
        long totalElements = applySearchParams(countQuery, fileId, filename, dateFrom, dateTo)
                .query(Long.class)
                .single();

        int totalPages = (int) Math.ceil((double) totalElements / size);
        return new PageResponse<>(content, totalElements, totalPages);
    }

    private String buildSearchQuery(StringBuilder sql, Long fileId, String filename, LocalDate dateFrom, LocalDate dateTo, String sortBy, String sortDirection) {
        if (fileId != null) sql.append(" AND sf.id = :fileId");
        if (filename != null && !filename.isBlank())
            sql.append(" AND LOWER(sf.original_filename) LIKE LOWER(:filename)");
        if (dateFrom != null) sql.append(" AND sf.uploaded_at >= :dateFrom");
        if (dateTo != null) sql.append(" AND sf.uploaded_at <= :dateTo");

        String validatedSortBy = validateFileSortField(sortBy);
        String direction = "desc".equalsIgnoreCase(sortDirection) ? "DESC" : "ASC";
        sql.append(String.format(" ORDER BY sf.%s %s", validatedSortBy, direction));

        return sql.toString();
    }

    private JdbcClient.StatementSpec applySearchParams(JdbcClient.StatementSpec query, Long fileId, String filename, LocalDate dateFrom, LocalDate dateTo) {
        if (fileId != null) query = query.param("fileId", fileId);
        if (filename != null && !filename.isBlank()) query = query.param("filename", "%" + filename + "%");
        if (dateFrom != null) query = query.param("dateFrom", dateFrom.atStartOfDay());
        if (dateTo != null) query = query.param("dateTo", dateTo.atTime(23, 59, 59));
        return query;
    }

    @Override
    public PageResponse<StoredFile> findAllDeletedFilesForAdmin(int page, int size, String sortBy, String sortDirection) {
        String validatedSortBy = validateFileSortField(sortBy);
        String direction = "desc".equalsIgnoreCase(sortDirection) ? "DESC" : "ASC";

        String dataQuery = String.format("""
                SELECT sf.id, sf.original_filename, sf.stored_filename, sf.content_type,
                       sf.size, sf.path, sf.deleted, sf.deleted_at, sf.uploaded_at,
                       c.id AS c_id, c.client_system_id AS c_client_system_id, c.name AS c_name,
                       c.storage_path, c.status, c.created_at, c.updated_at, c.deleted_at AS c_deleted_at,
                       d.id AS d_id, d.client_id AS d_client_id, d.name AS d_name,
                       d.system AS d_is_system, d.deleted AS d_is_deleted
                FROM qa_cloud.public.stored_files sf
                JOIN qa_cloud.public.clients c ON sf.client_id = c.id
                JOIN qa_cloud.public.directories d ON sf.directory_id = d.id
                WHERE sf.deleted = true ORDER BY sf.%s %s
                """, validatedSortBy, direction);

        return executePagedQuery(
                dataQuery,
                "SELECT COUNT(*) FROM qa_cloud.public.stored_files WHERE deleted = true",
                page, size
        );
    }

    @Override
    public PageResponse<StoredFile> findDeletedFilesByClientId(Long clientId, int page, int size) {
        return executePagedQueryWithParam(
                """
                        SELECT sf.id, sf.original_filename, sf.stored_filename, sf.content_type,
                               sf.size, sf.path, sf.deleted, sf.deleted_at, sf.uploaded_at,
                               c.id AS c_id, c.client_system_id AS c_client_system_id, c.name AS c_name,
                               c.storage_path, c.status, c.created_at, c.updated_at, c.deleted_at AS c_deleted_at,
                               d.id AS d_id, d.client_id AS d_client_id, d.name AS d_name,
                               d.system AS d_is_system, d.deleted AS d_is_deleted
                        FROM qa_cloud.public.stored_files sf
                        JOIN qa_cloud.public.clients c ON sf.client_id = c.id
                        JOIN qa_cloud.public.directories d ON sf.directory_id = d.id
                        WHERE sf.deleted = true AND sf.client_id = :client_id ORDER BY sf.deleted_at DESC
                        """,
                "SELECT COUNT(*) FROM qa_cloud.public.stored_files WHERE deleted = true AND client_id = :client_id",
                "client_id", clientId, page, size
        );
    }


    @Override
    public PageResponse<StoredFile> findArchivedFiles(int page, int size, String clientSystemId) {
        int offset = page * size;

        String baseQuery = """
                SELECT sf.*
                FROM qa_cloud.public.stored_files sf
                JOIN qa_cloud.public.clients c ON sf.client_id = c.id
                JOIN qa_cloud.public.directories d ON sf.directory_id = d.id
                WHERE sf.deleted = true
                  AND c.client_system_id = 'SUPER_ADMIN'
                  AND d.system = true
                  AND d.name LIKE 'ARCHIVE_%'
                """;

        String countQuery = """
                SELECT COUNT(*)
                FROM qa_cloud.public.stored_files sf
                JOIN qa_cloud.public.clients c ON sf.client_id = c.id
                JOIN qa_cloud.public.directories d ON sf.directory_id = d.id
                WHERE sf.deleted = true
                  AND c.client_system_id = 'SUPER_ADMIN'
                  AND d.system = true
                  AND d.name LIKE 'ARCHIVE_%'
                """;

        if (clientSystemId != null && !clientSystemId.trim().isEmpty()) {
            String clientFilter = " AND d.name = :archiveName";
            baseQuery += clientFilter;
            countQuery += clientFilter;
        }

        baseQuery += " ORDER BY sf.deleted_at DESC LIMIT :limit OFFSET :offset";

        var dataQueryBuilder = jdbc.sql(baseQuery)
                .param("limit", size)
                .param("offset", offset);

        if (clientSystemId != null && !clientSystemId.trim().isEmpty()) {
            dataQueryBuilder = dataQueryBuilder.param("archiveName", "ARCHIVE_" + clientSystemId);
        }

        List<StoredFile> content = dataQueryBuilder.query(StoredFile.class).list();

        var countQueryBuilder = jdbc.sql(countQuery);

        if (clientSystemId != null && !clientSystemId.trim().isEmpty()) {
            countQueryBuilder = countQueryBuilder.param("archiveName", "ARCHIVE_" + clientSystemId);
        }

        long totalElements = countQueryBuilder.query(Long.class).single();

        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new PageResponse<>(content, totalElements, totalPages);
    }

    @Override
    public PageResponse<StoredFile> findAllFilesForAdmin(int page, int size, String sortBy, String sortDirection) {
        String validatedSortBy = validateFileSortField(sortBy);
        String direction = "desc".equalsIgnoreCase(sortDirection) ? "DESC" : "ASC";

        String dataQuery = String.format("""
                SELECT sf.id, sf.original_filename, sf.stored_filename, sf.uploaded_at, sf.size,
                       d.id AS d_id, d.client_id AS d_client_id, d.name AS d_name,
                       d.system AS d_is_system, d.deleted AS d_is_deleted
                FROM qa_cloud.public.stored_files sf
                JOIN qa_cloud.public.directories d ON sf.directory_id = d.id
                WHERE sf.deleted = false ORDER BY sf.%s %s
                """, validatedSortBy, direction);

        return executePagedQuery(
                dataQuery,
                "SELECT COUNT(*) FROM qa_cloud.public.stored_files WHERE deleted = false",
                page, size
        );
    }

    private String validateFileSortField(String sortBy) {
        return switch (sortBy.toLowerCase()) {
            case "original_filename", "filename" -> "original_filename";
            case "stored_filename" -> "stored_filename";
            case "size" -> "size";
            case "uploaded_at", "uploadedat" -> "uploaded_at";
            case "deleted_at", "deletedat" -> "deleted_at";
            default -> "id";
        };
    }

    private PageResponse<StoredFile> executePagedQuery(String dataQuery, String countQuery, int page, int size) {
        int offset = page * size;

        List<StoredFile> content = jdbc.sql(dataQuery + " LIMIT :limit OFFSET :offset")
                .param("limit", size)
                .param("offset", offset)
                .query(new StoredFileWithDirectoryRowMapper())
                .list();

        long totalElements = jdbc.sql(countQuery)
                .query(Long.class)
                .single();

        return new PageResponse<>(content, totalElements, (int) Math.ceil((double) totalElements / size));
    }

    private PageResponse<StoredFile> executePagedQueryWithParam(String dataQuery, String countQuery,
                                                                String paramName, Object paramValue, int page, int size) {
        int offset = page * size;

        List<StoredFile> content = jdbc.sql(dataQuery + " LIMIT :limit OFFSET :offset")
                .param("limit", size)
                .param("offset", offset)
                .param(paramName, paramValue)
                .query(new StoredFileWithDirectoryRowMapper())
                .list();

        long totalElements = jdbc.sql(countQuery)
                .param(paramName, paramValue)
                .query(Long.class)
                .single();

        return new PageResponse<>(content, totalElements, (int) Math.ceil((double) totalElements / size));
    }

}