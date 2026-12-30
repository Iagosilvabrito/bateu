package dev.bateu.reconciliation.web;

import dev.bateu.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReconciliationControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void shouldReturnTheReconciliationSummary() throws Exception {
        Long companyId = jdbc.queryForObject(
                "INSERT INTO company (name) VALUES ('Academia Fictícia Ltda') RETURNING id", Long.class);

        mvc.perform(post("/api/companies/{id}/reconciliations", companyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matched").value(0))
                .andExpect(jsonPath("$.unmatched").value(0));
    }

    @Test
    void shouldReturn404WhenTheCompanyDoesNotExist() throws Exception {
        mvc.perform(post("/api/companies/{id}/reconciliations", 999_999))
                .andExpect(status().isNotFound());
    }
}
