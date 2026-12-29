package dev.bateu.company;

public class CompanyNotFoundException extends RuntimeException {

    public CompanyNotFoundException(Long companyId) {
        super("Empresa " + companyId + " não encontrada");
    }
}
