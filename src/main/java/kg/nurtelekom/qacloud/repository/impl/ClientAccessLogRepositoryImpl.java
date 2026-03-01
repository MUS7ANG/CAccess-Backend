package kg.nurtelekom.qacloud.repository.impl;

import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.model.ClientAccessLog;
import kg.nurtelekom.qacloud.repository.ClientAccessLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ClientAccessLogRepositoryImpl implements ClientAccessLogRepository {
    
    private final JdbcClient jdbcClient;

    @Override
    public void save(ClientAccessLog log) {
        jdbcClient.sql("""
                        INSERT INTO client_access_logs
                        (client_id, user_id, username, action, resource, ip_address, success, message, created_at)
                        VALUES (:clientId, :userId, :username, :action, :resource, :ipAddress, :success, :message, :createdAt)
                        """)
                .param("clientId", log.getClientId())
                .param("userId", log.getUserId())
                .param("username", log.getUsername())
                .param("action", log.getAction())
                .param("resource", log.getResource())
                .param("ipAddress", log.getIpAddress())
                .param("success", log.isSuccess())
                .param("message", log.getMessage())
                .param("createdAt", log.getCreatedAt())
                .update();
    }

    @Override
    public PageResponse<ClientAccessLog> findByClientId(Long clientId, int page, int size) {
        int offset = page * size;

        List<ClientAccessLog> content = jdbcClient.sql("""
                SELECT * FROM qa_cloud.public.client_access_logs
                WHERE client_id = :clientId
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
                """)
                .param("clientId", clientId)
                .param("limit", size)
                .param("offset", offset)
                .query(ClientAccessLog.class)
                .list();

        long totalElements = jdbcClient.sql("""
                SELECT COUNT(*) FROM qa_cloud.public.client_access_logs
                WHERE client_id = :clientId
                """)
                .param("clientId", clientId)
                .query(Long.class)
                .single();

        int totalPages = (int) Math.ceil((double) totalElements / size);
        return new PageResponse<>(content, totalElements, totalPages);
    }

    @Override
    public PageResponse<ClientAccessLog> findAll(int page, int size) {
        int offset = page * size;

        List<ClientAccessLog> content = jdbcClient.sql("""
                SELECT * FROM qa_cloud.public.client_access_logs
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
                """)
                .param("limit", size)
                .param("offset", offset)
                .query(ClientAccessLog.class)
                .list();

        long totalElements = jdbcClient.sql("""
                SELECT COUNT(*) FROM qa_cloud.public.client_access_logs
                """)
                .query(Long.class)
                .single();

        int totalPages = (int) Math.ceil((double) totalElements / size);
        return new PageResponse<>(content, totalElements, totalPages);
    }

    @Override
    public List<ClientAccessLog> findByClientIdAndDateRange(Long clientId, LocalDateTime from, LocalDateTime to) {
        return jdbcClient.sql("""
                SELECT * FROM qa_cloud.public.client_access_logs
                WHERE client_id = :clientId
                AND created_at BETWEEN :from AND :to
                ORDER BY created_at DESC
                """)
                .param("clientId", clientId)
                .param("from", from)
                .param("to", to)
                .query(ClientAccessLog.class)
                .list();
    }

    @Override
    public List<ClientAccessLog> findByAction(String action) {
        return jdbcClient.sql("""
                SELECT * FROM qa_cloud.public.client_access_logs
                WHERE action = :action
                ORDER BY created_at DESC
                """)
                .param("action", action)
                .query(ClientAccessLog.class)
                .list();
    }

    @Override
    public void deleteOldLogs(LocalDateTime before) {
        jdbcClient.sql("""
                DELETE FROM qa_cloud.public.client_access_logs
                WHERE created_at < :before
                """)
                .param("before", before)
                .update();
    }
}