package kg.nurtelekom.qacloud.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.enums.LogAction;
import kg.nurtelekom.qacloud.model.ClientAccessLog;
import kg.nurtelekom.qacloud.repository.ClientAccessLogRepository;
import kg.nurtelekom.qacloud.security.AuthenticationResolver;
import kg.nurtelekom.qacloud.service.AccessLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccessLogServiceImpl implements AccessLogService {

    private final ClientAccessLogRepository repository;
    private final AuthenticationResolver authResolver;

    @Override
    public void logAction(LogAction action, String resource, boolean success, String message) {
        try {
            Long clientId = authResolver.getClientId();
            Long userId = authResolver.getUserId();
            String username = authResolver.getUsername();

            logAction(clientId, userId, username, action, resource, success, message);
        } catch (Exception e) {
            log.error("Не удалось залогировать действие: {}", action, e);
        }
    }

    @Override
    public void logAction(Long clientId, Long userId, String username, LogAction action,
                          String resource, boolean success, String message) {
        try {
            log.info("Попытка записи действия: {} для клиента: {} пользователь: {} ресурс: {}",
                    action, clientId, username, resource);

            ClientAccessLog accessLog = ClientAccessLog.builder()
                    .clientId(clientId)
                    .userId(userId)
                    .username(username)
                    .action(action.name())
                    .resource(resource)
                    .success(success)
                    .message(message)
                    .ipAddress(getClientIpAddress())
                    .createdAt(LocalDateTime.now())
                    .build();

            repository.save(accessLog);

            log.info("Успешно записано действие: {} для пользователя: {}", action, username);
        } catch (Exception e) {
            log.error("Не удалось сохранить лог доступа для действия: {}", action, e);
        }
    }

    @Override
    public PageResponse<ClientAccessLog> getLogsByClientId(Long clientId, int page, int size) {
        return repository.findByClientId(clientId, page, size);
    }

    @Override
    public PageResponse<ClientAccessLog> getAllLogs(int page, int size) {
        return repository.findAll(page, size);
    }

    @Override
    public List<ClientAccessLog> getLogsByDateRange(Long clientId, LocalDateTime from, LocalDateTime to) {
        return repository.findByClientIdAndDateRange(clientId, from, to);
    }

    @Override
    public void cleanupOldLogs(int daysToKeep) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysToKeep);
        repository.deleteOldLogs(cutoffDate);
        log.info("Очищены логи доступа старше {} дней", daysToKeep);
    }

    private String getClientIpAddress() {

        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String xForwardedFor = request.getHeader("X-Forwarded-For");
                if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                    return xForwardedFor.split(",")[0].trim();
                }
                return request.getRemoteAddr();
            }
        } catch (Exception e) {
            log.debug("Не удалось получить IP адрес клиента", e);
        }
        return "Неизвестно";
    }
}