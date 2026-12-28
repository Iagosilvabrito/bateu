package dev.bateu.importing.application;

import dev.bateu.TestcontainersConfiguration;
import dev.bateu.importing.infrastructure.BankTransactionRepository;
import dev.bateu.importing.infrastructure.csv.CsvParseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Teste de integração: usa um Postgres de verdade (Testcontainers), porque a
 * promessa a cobrar ("não duplica") depende da constraint UNIQUE do banco.
 * O @Transactional desfaz tudo no fim de cada teste, então um não suja o outro.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class StatementImportServiceTest {

    private static final String STATEMENT = """
            data;valor;descricao;nome_pagador;id_transacao
            01/12/2026;150,00;PIX RECEBIDO;Maria Souza;E00000000202612010001
            02/12/2026;1.234,56;PIX RECEBIDO;João Lima;E00000000202612020002
            03/12/2026;-80,00;PIX ENVIADO;;E00000000202612030003
            """;

    @Autowired
    private StatementImportService service;

    @Autowired
    private BankTransactionRepository repository;

    @Autowired
    private JdbcTemplate jdbc;

    private Long companyId;

    @BeforeEach
    void createCompany() {
        companyId = createCompany("Empresa Fictícia Ltda");
    }

    @Test
    void shouldImportAllRowsOfANewStatement() {
        ImportResult result = service.importCsv(companyId, toInputStream(STATEMENT));

        assertEquals(new ImportResult(3, 0), result);
        assertEquals(3, repository.count());
    }

    @Test
    void shouldNotDuplicateWhenTheSameStatementIsImportedTwice() {
        service.importCsv(companyId, toInputStream(STATEMENT));

        ImportResult second = service.importCsv(companyId, toInputStream(STATEMENT));

        assertEquals(new ImportResult(0, 3), second);
        assertEquals(3, repository.count());
    }

    @Test
    void shouldImportOnlyTheNewRowsOfAnOverlappingStatement() {
        service.importCsv(companyId, toInputStream(STATEMENT));
        String overlapping = """
                data;valor;descricao;nome_pagador;id_transacao
                03/12/2026;-80,00;PIX ENVIADO;;E00000000202612030003
                04/12/2026;99,90;PIX RECEBIDO;Ana Costa;E00000000202612040004
                """;

        ImportResult result = service.importCsv(companyId, toInputStream(overlapping));

        assertEquals(new ImportResult(1, 1), result);
        assertEquals(4, repository.count());
    }

    @Test
    void shouldImportTheSameTransactionForAnotherCompany() {
        Long otherCompanyId = createCompany("Outra Empresa Fictícia Ltda");
        service.importCsv(companyId, toInputStream(STATEMENT));

        ImportResult result = service.importCsv(otherCompanyId, toInputStream(STATEMENT));

        assertEquals(new ImportResult(3, 0), result);
        assertEquals(6, repository.count());
    }

    @Test
    void shouldSaveNothingWhenALineIsInvalid() {
        String broken = """
                data;valor;descricao;nome_pagador;id_transacao
                01/12/2026;150,00;PIX RECEBIDO;Maria Souza;E00000000202612010001
                02/12/2026;abc;PIX RECEBIDO;João Lima;E00000000202612020002
                """;

        assertThrows(CsvParseException.class,
                () -> service.importCsv(companyId, toInputStream(broken)));

        assertEquals(0, repository.count());
    }

    private Long createCompany(String name) {
        return jdbc.queryForObject(
                "INSERT INTO company (name) VALUES (?) RETURNING id", Long.class, name);
    }

    private InputStream toInputStream(String csv) {
        return new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8));
    }
}
