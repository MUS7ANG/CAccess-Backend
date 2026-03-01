package kg.nurtelekom.qacloud.repository;

import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.model.ClientAccessLog;

import java.time.LocalDateTime;
import java.util.List;

public interface ClientAccessLogRepository {
    void save(ClientAccessLog log);
    
    PageResponse<ClientAccessLog> findByClientId(Long clientId, int page, int size);
    
    PageResponse<ClientAccessLog> findAll(int page, int size);
    
    List<ClientAccessLog> findByClientIdAndDateRange(
            Long clientId, 
            LocalDateTime from, 
            LocalDateTime to
    );
    
    List<ClientAccessLog> findByAction(String action);
    
    void deleteOldLogs(LocalDateTime before);
}