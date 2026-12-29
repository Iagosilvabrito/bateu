package dev.bateu.importing.web;

import dev.bateu.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testa o caminho completo de uma requisição HTTP de upload:
 * controller → service → banco (Postgres do Testcontainers) → resposta JSON.
 * O MockMvc simula a requisição sem precisar subir um servidor de verdade.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StatementImportControllerTest {

    private static final String STATEMENT = """
            data;valor;descricao;nome_pagador;id_transacao
            01/12/2026;150,00;PIX RECEBIDO;Maria Souza;E00000000202612010001
            02/12/2026;1.234,56;PIX RECEBIDO;João Lima;E00000000202612020002
            03/12/2026;-80,00;PIX ENVIADO;;E00000000202612030003
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    private Long companyId;

    @BeforeEach
    void createCompany() {
        companyId = jdbc.queryForObject(
                "INSERT INTO company (name) VALUES ('Empresa Fictícia Ltda') RETURNING id", Long.class);
    }

    @Test
    void shouldReturnTheImportSummary() throws Exception {
        mvc.perform(multipart("/api/companies/{id}/statements", companyId).file(csvFile(STATEMENT)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(3))
                .andExpect(jsonPath("$.duplicates").value(0));
    }

    @Test
    void shouldReportDuplicatesWhenTheSameFileIsUploadedTwice() throws Exception {
        mvc.perform(multipart("/api/companies/{id}/statements", companyId).file(csvFile(STATEMENT)));

        mvc.perform(multipart("/api/companies/{id}/statements", companyId).file(csvFile(STATEMENT)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(0))
                .andExpect(jsonPath("$.duplicates").value(3));
    }

    @Test
    void shouldReturn400WithTheLineNumberWhenTheCsvIsInvalid() throws Exception {
        String broken = """
                data;valor;descricao;nome_pagador;id_transacao
                01/12/2026;150,00;PIX RECEBIDO;Maria Souza;E00000000202612010001
                02/12/2026;abc;PIX RECEBIDO;João Lima;E00000000202612020002
                """;

        mvc.perform(multipart("/api/companies/{id}/statements", companyId).file(csvFile(broken)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Extrato CSV inválido"))
                .andExpect(jsonPath("$.detail", startsWith("Linha 3")));
    }

    @Test
    void shouldReturn400WhenTheFileIsEmpty() throws Exception {
        mvc.perform(multipart("/api/companies/{id}/statements", companyId).file(csvFile("")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenTheCompanyDoesNotExist() throws Exception {
        mvc.perform(multipart("/api/companies/{id}/statements", 999_999).file(csvFile(STATEMENT)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Empresa não encontrada"));
    }

    private MockMultipartFile csvFile(String content) {
        return new MockMultipartFile("file", "extrato.csv", "text/csv",
                content.getBytes(StandardCharsets.UTF_8));
    }
}
