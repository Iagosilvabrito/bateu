package dev.bateu.reconciliation.web;

import dev.bateu.reconciliation.application.ReconciliationResult;
import dev.bateu.reconciliation.application.ReconciliationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/companies/{companyId}/reconciliations")
@RequiredArgsConstructor
public class ReconciliationController {

    private final ReconciliationService service;

    @PostMapping
    public ReconciliationResult reconcile(@PathVariable Long companyId) {
        return service.reconcile(companyId);
    }
}
