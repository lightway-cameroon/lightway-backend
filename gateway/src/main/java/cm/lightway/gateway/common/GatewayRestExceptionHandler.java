package cm.lightway.gateway.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.net.URI;
import java.util.Map;

@RestControllerAdvice
public class GatewayRestExceptionHandler {

    @ExceptionHandler(UpstreamException.class)
    ProblemDetail onUpstream(UpstreamException exception) {
        ErrorMapper.Mapped mapped = ErrorMapper.map(exception.status(), exception.body());
        return problem(exception.status(), mapped.code(), mapped.message(), mapped.extensions());
    }

    @ExceptionHandler(ResourceAccessException.class)
    ProblemDetail onUnavailable(ResourceAccessException exception) {
        return problem(503, "SERVICE_UNAVAILABLE", "Service momentanément indisponible", Map.of());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ProblemDetail onTooLarge(MaxUploadSizeExceededException exception) {
        return problem(400, "VALIDATION_FAILED", "La photo de profil dépasse 2 Mo", Map.of());
    }

    @ExceptionHandler({MissingServletRequestPartException.class, MultipartException.class})
    ProblemDetail onBadUpload(Exception exception) {
        return problem(400, "VALIDATION_FAILED", "La requête est invalide", Map.of());
    }

    private static ProblemDetail problem(int status, String code, String detail, Map<String, Object> extensions) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(status), detail);
        problem.setTitle(detail);
        problem.setType(URI.create("urn:lightway:error:" + code));
        problem.setProperty("code", code);
        extensions.forEach(problem::setProperty);
        return problem;
    }
}
