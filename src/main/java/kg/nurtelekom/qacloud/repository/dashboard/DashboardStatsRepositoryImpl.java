package kg.nurtelekom.qacloud.repository.dashboard;

import kg.nurtelekom.qacloud.dto.dashboard.AllClientsFileStatsDto;
import kg.nurtelekom.qacloud.dto.dashboard.ClientFileStatsDto;
import kg.nurtelekom.qacloud.mapper.ClientFileStatsRowMapper;
import kg.nurtelekom.qacloud.util.SizeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class DashboardStatsRepositoryImpl implements DashboardStatsRepository {
    private final JdbcClient jdbcClient;

    @Override
    public Long findTotalClients() {

        return jdbcClient
                .sql("""
                        SELECT COUNT(*)
                        FROM qa_cloud.public.clients
                        WHERE status = 'ACTIVE'
                        """)
                .query(Long.class)
                .optional()
                .orElse(0L);
    }

    @Override
    public Long findTotalFiles() {

        return jdbcClient
                .sql("""
                        SELECT COUNT(f.id)
                        FROM qa_cloud.public.stored_files f
                        JOIN qa_cloud.public.clients c ON c.id = f.client_id
                        WHERE c.status = 'ACTIVE'
                          AND f.deleted = false
                        """)
                .query(Long.class)
                .optional()
                .orElse(0L);
    }


    @Override
    public List<AllClientsFileStatsDto> findTopClientsByFileCount(int limit) {

        return jdbcClient.sql("""
                        SELECT
                            c.id        AS client_id,
                            c.name      AS client_name,
                            COUNT(f.id) AS file_count,
                            COALESCE(SUM(f.size), 0) AS total_size_bytes
                        FROM qa_cloud.public.clients c
                        LEFT JOIN qa_cloud.public.stored_files f
                            ON f.client_id = c.id
                           AND f.deleted = false
                        WHERE c.status = 'ACTIVE'
                        GROUP BY c.id, c.name
                        ORDER BY file_count DESC
                        LIMIT :limit
                        """)
                .param("limit", limit)
                .query(new ClientFileStatsRowMapper())
                .list();
    }

    @Override
    public double findTotalSizeBytes() {

        return jdbcClient
                .sql("""
                        SELECT COALESCE(SUM(f.size), 0)
                        FROM qa_cloud.public.stored_files f
                        JOIN qa_cloud.public.clients c ON c.id = f.client_id
                        WHERE c.status = 'ACTIVE'
                          AND f.deleted = false
                        """)
                .query(Double.class)
                .optional()
                .orElse(0.0);
    }

    @Override
    public ClientFileStatsDto getClientFileStats(long clientId) {

        return jdbcClient.sql("""
                        SELECT
                            COUNT(f.id) AS file_count,
                            COALESCE(SUM(f.size), 0) AS total_size_bytes
                        FROM qa_cloud.public.stored_files f
                        JOIN qa_cloud.public.clients c ON c.id = f.client_id
                        WHERE f.client_id = :clientId
                          AND c.status = 'ACTIVE'
                          AND f.deleted = false
                        """)
                .param("clientId", clientId)
                .query((rs, rowNum) -> {
                    long fileCount = rs.getLong("file_count");
                    long totalSizeBytes = rs.getLong("total_size_bytes");

                    double totalSizeMB = SizeUtils.bytesToMB(totalSizeBytes);

                    return new ClientFileStatsDto(fileCount, totalSizeMB, null);
                })
                .optional()
                .orElse(new ClientFileStatsDto(0, 0.0, null));
    }
}