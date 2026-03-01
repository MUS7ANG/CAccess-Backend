package kg.nurtelekom.qacloud.service;

import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.enums.LogAction;
import kg.nurtelekom.qacloud.model.ClientAccessLog;

import java.time.LocalDateTime;
import java.util.List;

public interface AccessLogService {
    
    void logAction(LogAction action, String resource, boolean success, String message);
    
    void logAction(Long clientId, Long userId, String username, LogAction action, 
                   String resource, boolean success, String message);
    
    PageResponse<ClientAccessLog> getLogsByClientId(Long clientId, int page, int size);
    
    PageResponse<ClientAccessLog> getAllLogs(int page, int size);
    
    List<ClientAccessLog> getLogsByDateRange(Long clientId, LocalDateTime from, LocalDateTime to);
    
    void cleanupOldLogs(int daysToKeep);
}