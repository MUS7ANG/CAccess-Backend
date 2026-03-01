package kg.nurtelekom.qacloud.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ErrorResponseFactory {

    public ErrorResponse build(
            HttpStatus status,
            String message,
            HttpServletRequest request
    ) {
        return ErrorResponse.of(
                status,
                message,
                request.getRequestURI()
        );
    }

    public ErrorResponse build(
            HttpStatus status,
            String message,
            Map<String, String> details,
            HttpServletRequest request
    ) {
        return ErrorResponse.of(
                status,
                message,
                request.getRequestURI(),
                details
        );
    }
}

