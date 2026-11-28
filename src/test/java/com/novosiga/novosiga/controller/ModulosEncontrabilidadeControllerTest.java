package com.novosiga.novosiga.controller;

import com.novosiga.novosiga.dto.SugestaoDTO;
import com.novosiga.novosiga.service.AlunoService;
import com.novosiga.novosiga.service.CursoService;
import com.novosiga.novosiga.service.DisciplinaService;
import com.novosiga.novosiga.service.PedidoService;
import com.novosiga.novosiga.service.ProdutoService;
import com.novosiga.novosiga.service.ProfessorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({
        AlunoController.class,
        ProfessorController.class,
        CursoController.class,
        DisciplinaController.class,
        PedidoController.class
})
@WithMockUser(username = "admin", roles = "ADMIN")
class ModulosEncontrabilidadeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AlunoService alunoService;
    @MockitoBean
    private ProfessorService professorService;
    @MockitoBean
    private CursoService cursoService;
    @MockitoBean
    private DisciplinaService disciplinaService;
    @MockitoBean
    private PedidoService pedidoService;
    @MockitoBean
    private ProdutoService produtoService;

    @Test
    void alunosListarESugestoesDevemFuncionarComFiltros() throws Exception {
        when(alunoService.buscarComFiltros("gui", 1, "SP")).thenReturn(List.of());
        when(cursoService.findAll()).thenReturn(List.of());
        when(alunoService.listarEstados()).thenReturn(List.of("SP"));
        when(alunoService.buscarSugestoes("gui")).thenReturn(
                List.of(new SugestaoDTO(1, "Guilherme", "123 • Jales/SP", "TSI", "/alunos/foto/1"))
        );

        mockMvc.perform(get("/alunos/listar").param("termo", "gui").param("cursoId", "1").param("estado", "SP"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("temFiltroAtivo", true))
                .andExpect(content().string(containsString("data-autocomplete-url=\"/alunos/sugestoes\"")))
                .andExpect(content().string(containsString("Nenhum aluno encontrado para os filtros aplicados")));

        mockMvc.perform(get("/alunos/sugestoes").param("termo", "gui"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].titulo").value("Guilherme"))
                .andExpect(jsonPath("$[0].urlImagem").value("/alunos/foto/1"));
    }

    @Test
    void professoresListarESugestoesDevemFuncionarComFiltros() throws Exception {
        when(professorService.buscarComFiltros("carlos", "Mestrado")).thenReturn(List.of());
        when(professorService.listarGraduacoes()).thenReturn(List.of("Mestrado"));
        when(professorService.buscarSugestoes("ca")).thenReturn(
                List.of(new SugestaoDTO(2, "Carlos", "CPF: 111", "Mestrado"))
        );

        mockMvc.perform(get("/professores/listar").param("termo", "carlos").param("graduacao", "Mestrado"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("temFiltroAtivo", true))
                .andExpect(content().string(containsString("data-autocomplete-url=\"/professores/sugestoes\"")));

        mockMvc.perform(get("/professores/sugestoes").param("termo", "ca"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].destaque").value("Mestrado"));
    }

    @Test
    void cursosListarESugestoesDevemFuncionarComFiltros() throws Exception {
        when(cursoService.buscarComFiltros("sistemas", 2000, 3000)).thenReturn(List.of());
        when(cursoService.buscarSugestoes("sis")).thenReturn(
                List.of(new SugestaoDTO(3, "Sistemas para Internet", "Tecnólogo", "2400 h"))
        );

        mockMvc.perform(get("/cursos/listar").param("termo", "sistemas").param("minCarga", "2000").param("maxCarga", "3000"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("temFiltroAtivo", true))
                .andExpect(content().string(containsString("data-autocomplete-url=\"/cursos/sugestoes\"")));

        mockMvc.perform(get("/cursos/sugestoes").param("termo", "sis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].destaque").value("2400 h"));
    }

    @Test
    void disciplinasListarESugestoesDevemFuncionarComFiltros() throws Exception {
        when(disciplinaService.buscarComFiltros("web", 1, 2, 40, 80)).thenReturn(List.of());
        when(cursoService.findAll()).thenReturn(List.of());
        when(professorService.findAll()).thenReturn(List.of());
        when(disciplinaService.buscarSugestoes("web")).thenReturn(
                List.of(new SugestaoDTO(4, "Projeto Web", "Sigla: PWEB", "80 h"))
        );

        mockMvc.perform(get("/disciplinas/listar")
                        .param("termo", "web")
                        .param("cursoId", "1")
                        .param("professorId", "2")
                        .param("minCarga", "40")
                        .param("maxCarga", "80"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("temFiltroAtivo", true))
                .andExpect(content().string(containsString("data-autocomplete-url=\"/disciplinas/sugestoes\"")));

        mockMvc.perform(get("/disciplinas/sugestoes").param("termo", "web"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Projeto Web"));
    }

    @Test
    void pedidosListarESugestoesDevemFuncionarComFiltros() throws Exception {
        LocalDate inicio = LocalDate.of(2026, 1, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);
        when(pedidoService.buscarComFiltros("arthur", inicio, fim, new BigDecimal("50"), new BigDecimal("500")))
                .thenReturn(List.of());
        when(pedidoService.buscarSugestoes("ar")).thenReturn(
                List.of(new SugestaoDTO(10, "Arthur", "Pedido #10 • 28/11/2026", "R$ 200,00"))
        );

        mockMvc.perform(get("/pedidos/listar")
                        .param("termo", "arthur")
                        .param("dataInicio", "2026-01-01")
                        .param("dataFim", "2026-12-31")
                        .param("minTotal", "50")
                        .param("maxTotal", "500"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("temFiltroAtivo", true))
                .andExpect(content().string(containsString("data-autocomplete-url=\"/pedidos/sugestoes\"")));

        mockMvc.perform(get("/pedidos/sugestoes").param("termo", "ar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Arthur"));
    }
}
