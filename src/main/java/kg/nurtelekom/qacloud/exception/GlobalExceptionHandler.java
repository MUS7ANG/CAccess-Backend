package kg.nurtelekom.qacloud.exception;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import java.sql.SQLException;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler {

    private final ErrorResponseFactory errorFactory;

    @ExceptionHandler(ClientNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleClientNotFoundException(ClientNotFoundException e, HttpServletRequest request) {
        log.error(e.getMessage(), e);

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorFactory.build(HttpStatus.NOT_FOUND, e.getMessage(), request));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFoundException(UserNotFoundException e, HttpServletRequest request) {
        log.error(e.getMessage(), e);

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorFactory.build(HttpStatus.NOT_FOUND, e.getMessage(), request));
    }

    @ExceptionHandler(DirectoryNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleDirectoryNotFoundException(DirectoryNotFoundException e, HttpServletRequest request) {
        log.error(e.getMessage(), e);

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorFactory.build(HttpStatus.NOT_FOUND, e.getMessage(), request));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException e,
            HttpServletRequest request
    ) {
        log.error(e.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorFactory.build(HttpStatus.BAD_REQUEST, e.getMessage(), request));
    }

    @ExceptionHandler(ClientAccessViolationException.class)
    public ResponseEntity<ErrorResponse> handleClientAccessViolation(
            ClientAccessViolationException e,
            HttpServletRequest request
    ) {
        log.error(e.getMessage());

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(errorFactory.build(HttpStatus.FORBIDDEN, e.getMessage(), request));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            HttpServletRequest request
    ) {
        AccessDeniedException e = new AccessDeniedException("Недостаточно прав для выполнения операции");
        log.error(e.getMessage());

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(errorFactory.build(HttpStatus.FORBIDDEN, e.getMessage(), request));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            HttpServletRequest request
    ) {
        BadCredentialsException e = new BadCredentialsException("Неверный логин или пароль");
        log.error(e.getMessage());

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(errorFactory.build(HttpStatus.UNAUTHORIZED, e.getMessage(), request));
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ErrorResponse> handleMissingRequestPart(
            MissingServletRequestPartException e,
            HttpServletRequest request
    ) {
        e = new MissingServletRequestPartException("Отсутствует обязательная часть запроса: " + e.getRequestPartName());
        log.error(e.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorFactory.build(HttpStatus.BAD_REQUEST, e.getMessage(), request));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceeded(
            MaxUploadSizeExceededException e,
            HttpServletRequest request
    ) {
        String message = "Размер файла превышает максимально допустимый размер";
        log.error(message, e);

        return ResponseEntity
                .status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(errorFactory.build(HttpStatus.PAYLOAD_TOO_LARGE, message, request));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingRequestParameter(
            MissingServletRequestParameterException e,
            HttpServletRequest request
    ) {
        e = new MissingServletRequestParameterException("Отсутствует параметр запроса: "
                + e.getParameterName(), e.getParameterType());
        log.error(e.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorFactory.build(HttpStatus.BAD_REQUEST, e.getMessage(), request));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(
            HttpMessageNotReadableException e,
            HttpServletRequest request
    ) {
        String message = "Отсутствует тело запроса или неверный формат данных";
        log.error(message, e);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorFactory.build(HttpStatus.BAD_REQUEST, message, request));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException e,
            HttpServletRequest request
    ) {
        String message = String.format("Неверный формат параметра '%s': ожидается %s", 
                e.getName(), e.getRequiredType().getSimpleName());
        log.error(message, e);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorFactory.build(HttpStatus.BAD_REQUEST, message, request));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(
            HttpServletRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(errorFactory.build(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Внутренняя ошибка сервера",
                        request
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e,
            HttpServletRequest request
    ) {

        Map<String, String> errors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        FieldError::getDefaultMessage,
                        (a, b) -> a
                ));
        log.error("Ошибка валидации полей", e);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorFactory.build(HttpStatus.BAD_REQUEST, "Ошибка валидации данных", errors, request));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException e,
            HttpServletRequest request
    ) {
        Map<String, String> errors = e.getConstraintViolations()
                .stream()
                .collect(Collectors.toMap(
                        v -> v.getPropertyPath().toString(),
                        ConstraintViolation::getMessage,
                        (a, b) -> a
                ));
        log.error("Ошибка валидации параметров", e);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorFactory.build(HttpStatus.BAD_REQUEST, e.getMessage(), errors, request));
    }

    @ExceptionHandler(FileNotFoundOnDiskException.class)
    public ResponseEntity<ErrorResponse> handleFileNotFound(
            FileNotFoundOnDiskException e,
            HttpServletRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorFactory.build(HttpStatus.NOT_FOUND, e.getMessage(), request));
    }

    @ExceptionHandler(EmptyFileException.class)
    public ResponseEntity<ErrorResponse> handleEmptyFile(
            EmptyFileException e,
            HttpServletRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorFactory.build(HttpStatus.BAD_REQUEST, e.getMessage(), request));
    }

    @ExceptionHandler(InvalidDirectoryNameException.class)
    public ResponseEntity<ErrorResponse> handleInvalidDirectoryName(
            InvalidDirectoryNameException e,
            HttpServletRequest request
    ) {
        log.error(e.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorFactory.build(HttpStatus.BAD_REQUEST, e.getMessage(), request));
    }

    @ExceptionHandler(FileStorageException.class)
    public ResponseEntity<ErrorResponse> handleFileStorage(
            FileStorageException e,
            HttpServletRequest request
    ) {
        log.error("Ошибка при работе с файловым хранилищем", e);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorFactory.build(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage(), request));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException e,
            HttpServletRequest request
    ) {
        String message = "Метод " + e.getMethod() + " не поддерживается для данного эндпоинта";
        log.error(message);

        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(errorFactory.build(HttpStatus.METHOD_NOT_ALLOWED, message, request));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(
            NoResourceFoundException e,
            HttpServletRequest request
    ) {
        String message = "Эндпоинт не найден: " + e.getResourcePath();
        log.error(message);

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorFactory.build(HttpStatus.NOT_FOUND, message, request));
    }

    @ExceptionHandler({DataAccessException.class, SQLException.class})
    public ResponseEntity<ErrorResponse> handleDataAccessException(
            Exception e,
            HttpServletRequest request
    ) {
        log.error("Ошибка работы с базой данных", e);

        String userMessage = "Ошибка обработки данных";
        
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorFactory.build(HttpStatus.INTERNAL_SERVER_ERROR, userMessage, request));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException e,
            HttpServletRequest request
    ) {
        log.error("Нарушение целостности данных", e);

        String userMessage = "Нарушение ограничений данных";
        
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorFactory.build(HttpStatus.BAD_REQUEST, userMessage, request));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(
            Exception e,
            HttpServletRequest request
    ) {
        log.error("Необработанное исключение", e);

        String userMessage = "Внутренняя ошибка сервера";

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorFactory.build(HttpStatus.INTERNAL_SERVER_ERROR, userMessage, request));
    }
}