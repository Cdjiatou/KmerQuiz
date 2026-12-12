package org.com.camerquiz.controllers;


import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.com.camerquiz.logging.CorrelationIdFilter;
import org.jboss.logging.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@Controller
public class ControllerExceptionHandler {

    @ExceptionHandler(Exception.class)

    public ResponseEntity<ProblemDetail> handleUnexpected(Exception exception, HttpServletRequest request) {

        String cid = MDC.get(CorrelationIdFilter.MDC_KEY).toString();

        log.error("Erreur inattendue sur {} {}", request.getMethod(), request.getRequestURI(), exception);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,

                "Erreur interne. Communiquez cet identifiant au support : " + cid);

        problem.setProperty("correlationId", cid);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }

}
