package com.novosiga.novosiga.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(NovoSigaController.class)
@WithMockUser(username = "admin", roles = "ADMIN")
class NovoSigaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sitemapHtmlDeveRenderizarLinksPrincipaisDoPortal() throws Exception {
        mockMvc.perform(get("/sitemap"))
                .andExpect(status().isOk())
                .andExpect(view().name("novosiga/sitemap"))
                .andExpect(content().string(containsString("Mapa do Site")))
                .andExpect(content().string(containsString("/produtos/listar")))
                .andExpect(content().string(containsString("/alunos/listar")))
                .andExpect(content().string(containsString("/sitemap.xml")));
    }

    @Test
    void sitemapXmlDeveRetornarXmlValidoComRotasPublicas() throws Exception {
        mockMvc.perform(get("/sitemap.xml"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">")))
                .andExpect(content().string(containsString("<loc>http://localhost/produtos/listar</loc>")))
                .andExpect(content().string(containsString("<loc>http://localhost/sitemap</loc>")));
    }
}
