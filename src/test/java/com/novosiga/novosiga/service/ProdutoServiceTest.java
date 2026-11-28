package com.novosiga.novosiga.service;

import com.novosiga.novosiga.dto.ProdutoSugestaoDTO;
import com.novosiga.novosiga.entity.Produto;
import com.novosiga.novosiga.repository.ProdutoRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private ProdutoService produtoService;

    @Test
    void buscarSugestoesDeveRetornarVazioQuandoTermoMenorQueDoisCaracteres() {
        assertTrue(produtoService.buscarSugestoes(null).isEmpty());
        assertTrue(produtoService.buscarSugestoes(" ").isEmpty());
        assertTrue(produtoService.buscarSugestoes("a").isEmpty());
        verify(produtoRepository, never()).buscarSugestoes(any(), any());
    }

    @Test
    void buscarSugestoesDeveNormalizarTermoELimitarCincoResultados() {
        List<ProdutoSugestaoDTO> esperado = List.of(
                new ProdutoSugestaoDTO(1, "Notebook Dell", "Dell", "Inspiron", new BigDecimal("3500.00"), true)
        );
        when(produtoRepository.buscarSugestoes("%note%", PageRequest.of(0, 5))).thenReturn(esperado);

        List<ProdutoSugestaoDTO> resultado = produtoService.buscarSugestoes("  NoTe  ");

        assertEquals(1, resultado.size());
        assertEquals("Notebook Dell", resultado.get(0).descricao());
        verify(produtoRepository).buscarSugestoes("%note%", PageRequest.of(0, 5));
    }

    @Test
    void listarMarcasDeveDelegarParaRepositorio() {
        when(produtoRepository.findMarcasDistintas()).thenReturn(List.of("Dell", "Logitech"));

        List<String> marcas = produtoService.listarMarcas();

        assertEquals(List.of("Dell", "Logitech"), marcas);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void buscarComFiltrosDeveInverterMinEMaxQuandoMinMaiorQueMax() {
        when(produtoRepository.findAll(any(Specification.class), eq(Sort.by("descricao").ascending())))
                .thenReturn(List.of());

        produtoService.buscarComFiltros("mouse", "Logitech", new BigDecimal("500.00"), new BigDecimal("100.00"));

        ArgumentCaptor<Specification<Produto>> specCaptor = ArgumentCaptor.forClass(Specification.class);
        verify(produtoRepository).findAll(specCaptor.capture(), eq(Sort.by("descricao").ascending()));

        Root<Produto> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path caminhoTexto = mock(Path.class);
        Path<BigDecimal> caminhoValor = mock(Path.class);
        Expression<String> lowerExpr = mock(Expression.class);
        Predicate pred = mock(Predicate.class);

        when(root.get("descricao")).thenReturn(caminhoTexto);
        when(root.get("marca")).thenReturn(caminhoTexto);
        when(root.get("modelo")).thenReturn(caminhoTexto);
        when(root.<BigDecimal>get("valor")).thenReturn(caminhoValor);
        when(cb.lower(any())).thenReturn(lowerExpr);
        when(cb.like(eq(lowerExpr), eq("%mouse%"))).thenReturn(pred);
        when(cb.or(any(), any(), any())).thenReturn(pred);
        when(cb.equal(eq(lowerExpr), eq("logitech"))).thenReturn(pred);
        when(cb.greaterThanOrEqualTo(eq(caminhoValor), eq(new BigDecimal("100.00")))).thenReturn(pred);
        when(cb.lessThanOrEqualTo(eq(caminhoValor), eq(new BigDecimal("500.00")))).thenReturn(pred);
        when(cb.and(any(Predicate[].class))).thenReturn(pred);

        specCaptor.getValue().toPredicate(root, query, cb);

        verify(cb).greaterThanOrEqualTo(caminhoValor, new BigDecimal("100.00"));
        verify(cb).lessThanOrEqualTo(caminhoValor, new BigDecimal("500.00"));
    }
}
