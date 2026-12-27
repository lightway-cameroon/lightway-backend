package cm.lightway.navigation_service.shared.infrastructure;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(DomainException.class)
    ProblemDetail onDomain(DomainException exception, HttpServletRequest request) {
        HttpStatus status = switch (exception.code()) {
            case "TRIP_NOT_FOUND", "DESTINATION_NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "TRIP_NOT_ACTIVE", "DESTINATION_LIMIT_REACHED" -> HttpStatus.CONFLICT;
            case "BATCH_TOO_LARGE" -> HttpStatus.PAYLOAD_TOO_LARGE;
            default -> HttpStatus.BAD_REQUEST;
        };
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, exception.getMessage());
        problem.setTitle(status.getReasonPhrase());
        problem.setType(URI.create("urn:lightway:error:" + exception.code()));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("code", exception.code());
        return problem;
    }
}
