package com.alicedeveloppementweb.tp_automatisation_tests.integration;

import com.alicedeveloppementweb.tp_automatisation_tests.config.TestSecurityConfig;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSecurityConfig.class)
@ActiveProfiles("test")
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void should_create_book() throws Exception {

        String json = """
            {
              "titre": "Dune",
              "auteur": "Frank Herbert",
              "annee": 1965
            }
        """;

        mockMvc.perform(
                        post("/api/books")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.titre").value("Dune"));
    }

    @Test
    void should_get_all_books() throws Exception {
        mockMvc.perform(
                        post("/api/books")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                            {
                                              "titre": "Dune",
                                              "auteur": "Frank Herbert",
                                              "annee": 1965
                                            }
                                        """)
                )
                .andExpect(status().isOk());

        mockMvc.perform(
                        post("/api/books")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                            {
                                              "titre": "1984",
                                              "auteur": "George Orwell",
                                              "annee": 1949
                                            }
                                        """)
                )
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].titre", hasItems("Dune", "1984")));

    }

    @Test
    void should_get_book_by_id() throws Exception {
        String response = mockMvc.perform(
                        post("/api/books")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                            {
                                              "titre": "Dune",
                                              "auteur": "Frank Herbert",
                                              "annee": 1965
                                            }
                                        """)
                )
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number id = JsonPath.read(response, "$.id");
        mockMvc.perform(get("/api/books/" + id.longValue()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("Dune"));
    }

    @Test
    void should_delete_book() throws Exception {
        String response = mockMvc.perform(
                        post("/api/books")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                            {
                                              "titre": "Dune",
                                              "auteur": "Frank Herbert",
                                              "annee": 1965
                                            }
                                        """)
                )
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number id = JsonPath.read(response, "$.id");
        mockMvc.perform(
                        get("/api/books/" + id.longValue())
                )
                .andExpect(status().isOk());

        mockMvc.perform(
                        delete("/api/books/" + id.longValue())
                )
                .andExpect(status().isOk());

        mockMvc.perform(
                        get("/api/books/" + id.longValue())
                )
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }
}