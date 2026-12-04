package cm.lightway.auth.shared.infrastructure.exception;

import cm.lightway.auth.shared.domain.exception.DomainException;
import cm.lightway.auth.shared.infrastructure.web.CorrelationIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DomainException.class)
    ProblemDetail onDomain(DomainException exception, HttpServletRequest request) {
        HttpStatus status = statusFor(exception.code());
        return problem(status, exception.code(), titleFor(status), exception.getMessage(), request, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail onBody(MethodArgumentNotValidException exception, HttpServletRequest request) {
        List<FieldErrorBody> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldErrorBody(error.getField(), error.getDefaultMessage()))
                .toList();
        return problem(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Données invalides", "La requête est invalide",
                request, errors);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    ProblemDetail onMethodValidation(HandlerMethodValidationException exception, HttpServletRequest request) {
        List<FieldErrorBody> errors = exception.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> new FieldErrorBody(
                                result.getMethodParameter().getParameterName(),
                                error.getDefaultMessage())))
                .toList();
        return problem(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Données invalides", "La requête est invalide",
                request, errors);
    }

    @ExceptionHandler({
            ConstraintViolationException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    ProblemDetail onBadRequest(Exception exception, HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Données invalides", "La requête est invalide",
                request, null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail onConflict(DataIntegrityViolationException exception, HttpServletRequest request) {
        String message = exception.getMostSpecificCause().getMessage();
        if (message != null && message.toLowerCase().contains("email")) {
            return problem(HttpStatus.CONFLICT, "EMAIL_ALREADY_USED", "Conflit", "Cette adresse e-mail est déjà utilisée",
                    request, null);
        }
        log.warn("Contrainte d'intégrité violée");
        return problem(HttpStatus.CONFLICT, "CONFLICT", "Conflit",
                "La requête entre en conflit avec l'état actuel", request, null);
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail onUnexpected(Exception exception, HttpServletRequest request) {
        log.error("Erreur interne", exception);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL", "Erreur interne",
                "Une erreur interne s'est produite", request, null);
    }

    private static ProblemDetail problem(
            HttpStatus status,
            String code,
            String title,
            String detail,
            HttpServletRequest request,
            List<FieldErrorBody> errors
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create("urn:lightway:error:" + code));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("code", code);
        String correlationId = MDC.get(CorrelationIdFilter.ATTRIBUTE);
        if (correlationId == null && request.getAttribute(CorrelationIdFilter.ATTRIBUTE) != null) {
            correlationId = request.getAttribute(CorrelationIdFilter.ATTRIBUTE).toString();
        }
        problem.setProperty("correlationId", correlationId);
        if (errors != null && !errors.isEmpty()) {
            problem.setProperty("errors", errors);
        }
        return problem;
    }

    private static HttpStatus statusFor(String code) {
        return switch (code) {
            case "INVALID_CREDENTIALS", "INVALID_REFRESH_TOKEN", "REFRESH_TOKEN_REUSE" -> HttpStatus.UNAUTHORIZED;
            case "ACCOUNT_LOCKED", "ACCOUNT_SUSPENDED" -> HttpStatus.FORBIDDEN;
            case "EMAIL_ALREADY_USED" -> HttpStatus.CONFLICT;
            case "SERVICE_UNAVAILABLE" -> HttpStatus.SERVICE_UNAVAILABLE;
            default -> HttpStatus.BAD_REQUEST;
        };
    }

    private static String titleFor(HttpStatus status) {
        return switch (status) {
            case UNAUTHORIZED -> "Non authentifié";
            case FORBIDDEN -> "Accès refusé";
            case CONFLICT -> "Conflit";
            case SERVICE_UNAVAILABLE -> "Service indisponible";
            case BAD_REQUEST -> "Données invalides";
            default -> status.getReasonPhrase();
        };
    }

    public record FieldErrorBody(String field, String message) {
    }
}
