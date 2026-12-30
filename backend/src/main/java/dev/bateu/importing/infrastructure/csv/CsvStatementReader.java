package dev.bateu.importing.infrastructure.csv;

import dev.bateu.importing.application.CsvTransactionRow;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Component
public class CsvStatementReader {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            private static final CSVFormat FORMAT =
                    CSVFormat.DEFAULT.builder().
                    setDelimiter(';').
                    setHeader().
                    setSkipHeaderRecord(true).
                    setTrim(true).
                    get();
    public List<CsvTransactionRow> read(InputStream input) {
        try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8); CSVParser parser = FORMAT.parse(reader)) {
            List<CsvTransactionRow> rows = new ArrayList<>();
            for (CSVRecord record : parser) {
                try {
                    rows.add(new CsvTransactionRow(
                            record.get("id_transacao"),
                            parseDate(record.get("data")),
                            parseAmount(record.get("valor")),
                            record.get("descricao"),
                            blankToNull(record.get("nome_pagador"))));
                } catch (DateTimeParseException | NumberFormatException e) {
                    throw new CsvParseException("Linha " + (record.getRecordNumber() + 1) + ": " + e.getMessage(), e);
                }
            }return rows;


        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao ler o arquivo CSV", e);
        }

    }

    private String blankToNull(String value) {
        if (value == null ||value.isBlank() ) {
            return null;
        }
        return value;
    }

    private BigDecimal parseAmount(String value) {
        return new BigDecimal(value.replace(".", "").replace(",", "."));
    }

    private LocalDate parseDate(String value) {
        return LocalDate.parse(value, DATE_FORMAT);
    }
}

