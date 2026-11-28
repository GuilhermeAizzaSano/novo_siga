package com.novosiga.novosiga.controller;

import com.novosiga.novosiga.dto.ProdutoSugestaoDTO;
import com.novosiga.novosiga.entity.Produto;
import com.novosiga.novosiga.service.ProdutoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(ProdutoController.class)
@WithMockUser(username = "admin", roles = "ADMIN")
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProdutoService produtoService;

    @Test
    void listarSemParametrosDeveCarregarProdutosEMarcasComFiltroInativo() throws Exception {
        Produto p = new Produto(1, "Caderno Universitário", "Tilibra", "10 Matérias", new BigDecimal("29.90"), null, null, null);
        when(produtoService.buscarComFiltros(null, null, null, null)).thenReturn(List.of(p));
        when(produtoService.listarMarcas()).thenReturn(List.of("Tilibra"));

        mockMvc.perform(get("/produtos/listar"))
                .andExpect(status().isOk())
                .andExpect(view().name("produto/listarProdutos"))
                .andExpect(model().attribute("produtos", List.of(p)))
                .andExpect(model().attribute("marcas", List.of("Tilibra")))
                .andExpect(model().attribute("temFiltroAtivo", false));
    }

    @Test
    void listarComFiltrosDeveRepassarParametrosEMarcarFiltroAtivo() throws Exception {
        when(produtoService.buscarComFiltros("note", "Dell", new BigDecimal("2000"), new BigDecimal("5000")))
                .thenReturn(List.of());
        when(produtoService.listarMarcas()).thenReturn(List.of("Dell"));

        mockMvc.perform(get("/produtos/listar")
                        .param("termo", "note")
                        .param("marca", "Dell")
                        .param("minPreco", "2000")
                        .param("maxPreco", "5000"))
                .andExpect(status().isOk())
                .andExpect(view().name("produto/listarProdutos"))
                .andExpect(model().attribute("termo", "note"))
                .andExpect(model().attribute("marcaSelecionada", "Dell"))
                .andExpect(model().attribute("minPreco", new BigDecimal("2000")))
                .andExpect(model().attribute("maxPreco", new BigDecimal("5000")))
                .andExpect(model().attribute("temFiltroAtivo", true));

        verify(produtoService).buscarComFiltros("note", "Dell", new BigDecimal("2000"), new BigDecimal("5000"));
    }

    @Test
    void sugestoesDeveRetornarJsonComListaDeProdutosSugeridos() throws Exception {
        List<ProdutoSugestaoDTO> sugestoes = List.of(
                new ProdutoSugestaoDTO(7, "Calculadora Científica", "Casio", "FX-82MS", new BigDecimal("89.90"), true)
        );
        when(produtoService.buscarSugestoes("calc")).thenReturn(sugestoes);

        mockMvc.perform(get("/produtos/sugestoes").param("termo", "calc"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].idProduto").value(7))
                .andExpect(jsonPath("$[0].descricao").value("Calculadora Científica"))
                .andExpect(jsonPath("$[0].marca").value("Casio"))
                .andExpect(jsonPath("$[0].valor").value(89.90))
                .andExpect(jsonPath("$[0].temImagem").value(true));
    }

    @Test
    void listarDeveRenderizarBarraDePesquisaFiltrosEEmptyStateDeBuscaSemResultados() throws Exception {
        when(produtoService.buscarComFiltros("inexistente", "Asus", null, null)).thenReturn(List.of());
        when(produtoService.listarMarcas()).thenReturn(List.of("Asus", "Dell"));

        mockMvc.perform(get("/produtos/listar")
                        .param("termo", "inexistente")
                        .param("marca", "Asus"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"campo-termo\"")))
                .andExpect(content().string(containsString("id=\"lista-sugestoes\"")))
                .andExpect(content().string(containsString("id=\"filtro-marca\"")))
                .andExpect(content().string(containsString("Nenhum produto encontrado para os filtros aplicados")))
                .andExpect(content().string(containsString("Limpar filtros")));
    }
}
