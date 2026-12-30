package dev.bateu.importing.infrastructure.csv;

import dev.bateu.importing.application.CsvTransactionRow;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvStatementReaderTest {

    private static final String CSV = """
            data;valor;descricao;nome_pagador;id_transacao
            01/12/2026;150,00;PIX RECEBIDO;Maria Souza;E00000000202612010001
            02/12/2026;1.234,56;PIX RECEBIDO;João Lima;E00000000202612020002
            03/12/2026;-80,00;PIX ENVIADO;;E00000000202612030003
            """;

    private final CsvStatementReader reader = new CsvStatementReader();

    @Test
    void shouldReadAllRows() {

        List<CsvTransactionRow> rows = reader.read(toInputStream(CSV));


        assertEquals(3, rows.size());
        assertEquals(new CsvTransactionRow(
                "E00000000202612010001",
                LocalDate.of(2026, 12, 1),
                new BigDecimal("150.00"),
                "PIX RECEBIDO",
                "Maria Souza"), rows.get(0));
    }

    private InputStream toInputStream(String csv) {
        return new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8));
    }
    @Test
    void shouldParseThousandsSeparator() {

        List<CsvTransactionRow> rows = reader.read(toInputStream(CSV));

        assertEquals(new BigDecimal("1234.56"),rows.get(1).amount());
    }

    @Test
    void shouldParseNegativeAmount() {

        List<CsvTransactionRow> rows = reader.read(toInputStream(CSV));

        assertEquals(new BigDecimal("-80.00"),rows.get(2).amount());
    }
    @Test
    void shouldConvertBlankPayerNameToNull() {

        List<CsvTransactionRow> rows = reader.read(toInputStream(CSV));

        assertNull(rows.get(2).payerName());
    }
    @Test
    void shouldReportLineNumberWhenAmountIsInvalid() {
        String csv = """
            data;valor;descricao;nome_pagador;id_transacao
            01/12/2026;150,00;PIX RECEBIDO;Maria Souza;E0001
            02/12/2026;abc;PIX RECEBIDO;João Lima;E0002
            """;

        CsvParseException exception = assertThrows(CsvParseException.class,
                () -> reader.read(toInputStream(csv)));

        assertEquals("Linha 3", exception.getMessage().substring(0, 7));
    }
}