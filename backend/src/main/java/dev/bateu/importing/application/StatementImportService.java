package dev.bateu.importing.application;

import dev.bateu.company.CompanyNotFoundException;
import dev.bateu.company.infrastructure.CompanyRepository;
import dev.bateu.importing.infrastructure.BankTransactionRepository;
import dev.bateu.importing.infrastructure.csv.CsvStatementReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatementImportService {

    private final CsvStatementReader csvReader;
    private final BankTransactionRepository repository;
    private final CompanyRepository companyRepository;

    /**
     * Lê o extrato CSV e grava as transações da empresa sem duplicar.
     * Tudo numa transação só: se uma linha do arquivo estiver errada,
     * nada é gravado (o arquivo inteiro é rejeitado).
     */
    @Transactional
    public ImportResult importCsv(Long companyId, InputStream csv) {
        if (!companyRepository.existsById(companyId)) {
            throw new CompanyNotFoundException(companyId);
        }

        List<CsvTransactionRow> rows = csvReader.read(csv);

        int imported = 0;
        for (CsvTransactionRow row : rows) {
            imported += repository.insertIfAbsent(
                    companyId,
                    row.externalId(),
                    row.transactionDate(),
                    row.amount(),
                    row.description(),
                    row.payerName());
        }

        return new ImportResult(imported, rows.size() - imported);
    }
}
