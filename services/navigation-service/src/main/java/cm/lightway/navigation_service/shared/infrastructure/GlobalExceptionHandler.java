package cm.lightway.navigation_service.shared.infrastructure;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail onInvalidRequest(MethodArgumentNotValidException exception, HttpServletRequest request) {
        ProblemDetail problem = invalidRequest("Requête invalide", request);
        List<Map<String, String>> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of(
                        "field", error.getField(),
                        "message", error.getDefaultMessage() == null ? "" : error.getDefaultMessage()))
                .toList();
        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail onMessageNotReadable(HttpMessageNotReadableException exception, HttpServletRequest request) {
        return invalidRequest("Corps de requête invalide", request);
    }

    @ExceptionHandler(DomainException.class)
    ProblemDetail onDomain(DomainException exception, HttpServletRequest request) {
        HttpStatus status = switch (exception.code()) {
            case "TRIP_NOT_FOUND", "DESTINATION_NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "TRIP_NOT_ACTIVE", "DESTINATION_LIMIT_REACHED" -> HttpStatus.CONFLICT;
            case "BATCH_TOO_LARGE" -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.BAD_REQUEST;
        };
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, exception.getMessage());
        problem.setTitle(status.getReasonPhrase());
        problem.setType(URI.create("urn:lightway:error:" + exception.code()));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("code", exception.code());
        return problem;
    }

    private ProblemDetail invalidRequest(String detail, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problem.setTitle(HttpStatus.BAD_REQUEST.getReasonPhrase());
        problem.setType(URI.create("urn:lightway:error:INVALID_REQUEST"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("code", "INVALID_REQUEST");
        return problem;
    }
}
