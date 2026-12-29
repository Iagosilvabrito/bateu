package dev.bateu.shared.web;

import dev.bateu.company.CompanyNotFoundException;
import dev.bateu.importing.infrastructure.csv.CsvParseException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Um lugar só que traduz exceções do sistema em respostas HTTP.
 * 4xx = o problema está no que o cliente mandou; 5xx = o problema é nosso.
 * A resposta segue o formato padrão "Problem Details" (RFC 9457).
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(CsvParseException.class)
    public ProblemDetail handleInvalidCsv(CsvParseException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        problem.setTitle("Extrato CSV inválido");
        return problem;
    }

    @ExceptionHandler(CompanyNotFoundException.class)
    public ProblemDetail handleCompanyNotFound(CompanyNotFoundException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        problem.setTitle("Empresa não encontrada");
        return problem;
    }
}
