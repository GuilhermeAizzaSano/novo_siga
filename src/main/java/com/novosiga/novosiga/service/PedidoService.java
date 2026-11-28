package com.novosiga.novosiga.service;

import com.novosiga.novosiga.dto.SugestaoDTO;
import com.novosiga.novosiga.entity.Aluno;
import com.novosiga.novosiga.entity.ItemDoPedido;
import com.novosiga.novosiga.entity.Pedido;
import com.novosiga.novosiga.entity.Produto;
import com.novosiga.novosiga.repository.PedidoRepository;
import com.novosiga.novosiga.repository.ProdutoRepository;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class PedidoService {

    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Transactional
    public Pedido salvarPedido(Pedido pedido) {
        pedido.setDataPedido(LocalDate.now());
        if (pedido.getItens() != null) {
            for (ItemDoPedido item : pedido.getItens()) {
                if (item.getProduto() != null && item.getProduto().getIdProduto() != null) {
                    Produto produto = produtoRepository.findById(item.getProduto().getIdProduto())
                            .orElseThrow(() -> new RuntimeException("Produto não encontrado com id: " + item.getProduto().getIdProduto()));
                    item.setPreco(produto.getValor().doubleValue());
                    item.atualizarSubtotal();
                    item.setPedido(pedido);
                }
            }
            pedido.atualizarTotal();
        }
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido save(Pedido pedido) {
        return pedidoRepository.save(pedido);
    }

    @Transactional(readOnly = true)
    public List<Pedido> findAll() {
        return pedidoRepository.findAll();
    }

    @Transactional
    public void deleteById(Integer id) {
        pedidoRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Pedido findByIdPedido(Integer id) {
        return pedidoRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Pedido> buscarComFiltros(String termo, LocalDate dataInicio, LocalDate dataFim,
                                         BigDecimal minTotal, BigDecimal maxTotal) {
        LocalDate inicio = dataInicio;
        LocalDate fim = dataFim;
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            LocalDate temp = inicio;
            inicio = fim;
            fim = temp;
        }

        BigDecimal min = (minTotal != null && minTotal.compareTo(BigDecimal.ZERO) >= 0) ? minTotal : null;
        BigDecimal max = (maxTotal != null && maxTotal.compareTo(BigDecimal.ZERO) >= 0) ? maxTotal : null;
        if (min != null && max != null && min.compareTo(max) > 0) {
            BigDecimal temp = min;
            min = max;
            max = temp;
        }

        LocalDate inicioEfetivo = inicio;
        LocalDate fimEfetivo = fim;
        BigDecimal minEfetivo = min;
        BigDecimal maxEfetivo = max;

        Specification<Pedido> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (termo != null && !termo.isBlank()) {
                String padrao = "%" + termo.trim().toLowerCase() + "%";
                Join<Pedido, Aluno> alunoJoin = root.join("aluno", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.like(cb.lower(alunoJoin.get("nomeAluno")), padrao),
                        cb.like(cb.lower(alunoJoin.get("cpfAluno")), padrao)
                ));
            }

            if (inicioEfetivo != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("dataPedido"), inicioEfetivo));
            }

            if (fimEfetivo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("dataPedido"), fimEfetivo));
            }

            if (minEfetivo != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("totalPedido"), minEfetivo));
            }

            if (maxEfetivo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("totalPedido"), maxEfetivo));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };

        return pedidoRepository.findAll(spec, Sort.by(Sort.Order.desc("dataPedido"), Sort.Order.desc("idPedido")));
    }

    @Transactional(readOnly = true)
    public List<SugestaoDTO> buscarSugestoes(String termo) {
        if (termo == null || termo.trim().length() < 2) {
            return List.of();
        }
        String padrao = "%" + termo.trim().toLowerCase() + "%";
        NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

        return pedidoRepository.buscarSugestoes(padrao, PageRequest.of(0, 5)).stream()
                .map(p -> {
                    String nomeAluno = p.getAluno() != null ? p.getAluno().getNomeAluno() : "Aluno não identificado";
                    String data = p.getDataPedido() != null ? p.getDataPedido().format(DATA_BR) : "-";
                    String total = p.getTotalPedido() != null ? moeda.format(p.getTotalPedido()) : "-";
                    return new SugestaoDTO(
                            p.getIdPedido(),
                            nomeAluno,
                            "Pedido #" + p.getIdPedido() + " • " + data,
                            total
                    );
                })
                .toList();
    }
}
