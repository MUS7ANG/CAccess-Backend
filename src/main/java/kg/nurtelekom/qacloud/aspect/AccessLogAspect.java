package kg.nurtelekom.qacloud.aspect;

import kg.nurtelekom.qacloud.enums.LogAction;
import kg.nurtelekom.qacloud.security.model.ClientPrincipal;
import kg.nurtelekom.qacloud.security.model.UserJwtPrincipal;
import kg.nurtelekom.qacloud.service.AccessLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AccessLogAspect {
    
    private final AccessLogService accessLogService;

    @Around("execution(* kg.nurtelekom.qacloud.controller.FileUploadController.upload*(..))")
    public Object logFileUpload(ProceedingJoinPoint joinPoint) throws Throwable {
        String fileName = extractFileName(joinPoint.getArgs());
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        try {
            Object result = joinPoint.proceed();
            logActionWithAuth(auth, LogAction.UPLOAD_FILE, fileName, true, "Файл успешно загружен");
            return result;
        } catch (Exception e) {
            logActionWithAuth(auth, LogAction.UPLOAD_FILE, fileName, false, "Ошибка загрузки: " + e.getMessage());
            throw e;
        }
    }

    @Around("execution(* kg.nurtelekom.qacloud.controller.FileDownloadController.downloadFileById(..))")
    public Object logFileDownload(ProceedingJoinPoint joinPoint) throws Throwable {
        String fileId = Arrays.toString(joinPoint.getArgs());
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        try {
            Object result = joinPoint.proceed();
            logActionWithAuth(auth, LogAction.DOWNLOAD_FILE, fileId, true, "Файл успешно скачан");
            return result;
        } catch (Exception e) {
            logActionWithAuth(auth, LogAction.DOWNLOAD_FILE, fileId, false, "Ошибка скачивания: " + e.getMessage());
            throw e;
        }
    }

    @Around("execution(* kg.nurtelekom.qacloud.controller.FileDownloadController.softDeleteFile(..))")
    public Object logFileDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        String fileId = Arrays.toString(joinPoint.getArgs());
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        try {
            Object result = joinPoint.proceed();
            logActionWithAuth(auth, LogAction.DELETE_FILE, fileId, true, "Файл успешно удален");
            return result;
        } catch (Exception e) {
            logActionWithAuth(auth, LogAction.DELETE_FILE, fileId, false, "Ошибка удаления: " + e.getMessage());
            throw e;
        }
    }

    @Around("execution(* kg.nurtelekom.qacloud.controller.DirectoryController.create*(..))")
    public Object logDirectoryCreate(ProceedingJoinPoint joinPoint) throws Throwable {
        String dirName = extractDirectoryName(joinPoint.getArgs());
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        try {
            Object result = joinPoint.proceed();
            logActionWithAuth(auth, LogAction.CREATE_DIRECTORY, dirName, true, "Директория успешно создана");
            return result;
        } catch (Exception e) {
            logActionWithAuth(auth, LogAction.CREATE_DIRECTORY, dirName, false, "Ошибка создания директории: " + e.getMessage());
            throw e;
        }
    }

    private String extractFileName(Object[] args) {
        for (Object arg : args) {
            if (arg instanceof MultipartFile file) {
                return file.getOriginalFilename();
            }
            if (arg instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof MultipartFile) {
                return ((MultipartFile) list.get(0)).getOriginalFilename() + " (и еще " + (list.size() - 1) + ")";
            }
        }
        return "unknown";
    }

    private String extractDirectoryName(Object[] args) {
        for (Object arg : args) {
            if (arg instanceof String str && !str.matches("\\d+")) {
                return str;
            }
        }
        return "unknown";
    }

    private void logActionWithAuth(Authentication auth, LogAction action, String resource, boolean success, String message) {
        try {
            Long clientId = null;
            Long userId = null;
            String username = "api_user";
            
            if (auth != null && auth.getPrincipal() instanceof UserJwtPrincipal userPrincipal) {
                clientId = userPrincipal.getClientId();
                userId = userPrincipal.getUserId();
                username = userPrincipal.getUsername();
            } else if (auth != null && auth.getPrincipal() instanceof ClientPrincipal clientPrincipal) {
                clientId = clientPrincipal.clientId();
                username = clientPrincipal.clientSystemId();
            }
            
            accessLogService.logAction(clientId, userId, username, action, resource, success, message);
        } catch (Exception e) {
            log.error("Failed to log action: {}", action, e);
        }
    }
}