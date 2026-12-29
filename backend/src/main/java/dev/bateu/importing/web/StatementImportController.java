package dev.bateu.importing.web;

import dev.bateu.importing.application.ImportResult;
import dev.bateu.importing.application.StatementImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/api/companies/{companyId}/statements")
@RequiredArgsConstructor
public class StatementImportController {

    private final StatementImportService service;

    /**
     * Recebe o extrato CSV (campo "file" de um formulário multipart) e importa.
     * Os erros viram resposta HTTP no ApiExceptionHandler.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportResult importStatement(@PathVariable Long companyId,
                                        @RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O arquivo enviado está vazio");
        }
        try (InputStream csv = file.getInputStream()) {
            return service.importCsv(companyId, csv);
        }
    }
}
