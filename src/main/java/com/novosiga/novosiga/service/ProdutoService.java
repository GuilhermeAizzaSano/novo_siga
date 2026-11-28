package com.novosiga.novosiga.service;

import com.novosiga.novosiga.dto.ProdutoSugestaoDTO;
import com.novosiga.novosiga.entity.Produto;
import com.novosiga.novosiga.repository.ProdutoRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProdutoService {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Transactional
    public Produto save(Produto produto) {
        return produtoRepository.save(produto);
    }

    @Transactional(readOnly = true)
    public List<Produto> findAll() {
        return produtoRepository.findAll();
    }

    @Transactional
    public void deleteById(Integer id) {
        produtoRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Produto findByIdProduto(Integer id) {
        return produtoRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Produto> buscarComFiltros(String termo, String marca, BigDecimal minPreco, BigDecimal maxPreco) {
        BigDecimal min = (minPreco != null && minPreco.compareTo(BigDecimal.ZERO) >= 0) ? minPreco : null;
        BigDecimal max = (maxPreco != null && maxPreco.compareTo(BigDecimal.ZERO) >= 0) ? maxPreco : null;

        if (min != null && max != null && min.compareTo(max) > 0) {
            BigDecimal temp = min;
            min = max;
            max = temp;
        }

        BigDecimal minEfetivo = min;
        BigDecimal maxEfetivo = max;

        Specification<Produto> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (termo != null && !termo.isBlank()) {
                String padrao = "%" + termo.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("descricao")), padrao),
                        cb.like(cb.lower(root.get("marca")), padrao),
                        cb.like(cb.lower(root.get("modelo")), padrao)
                ));
            }

            if (marca != null && !marca.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("marca")), marca.trim().toLowerCase()));
            }

            if (minEfetivo != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("valor"), minEfetivo));
            }

            if (maxEfetivo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("valor"), maxEfetivo));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };

        return produtoRepository.findAll(spec, Sort.by("descricao").ascending());
    }

    @Transactional(readOnly = true)
    public List<String> listarMarcas() {
        return produtoRepository.findMarcasDistintas();
    }

    @Transactional(readOnly = true)
    public List<ProdutoSugestaoDTO> buscarSugestoes(String termo) {
        if (termo == null || termo.trim().length() < 2) {
            return List.of();
        }
        String padrao = "%" + termo.trim().toLowerCase() + "%";
        return produtoRepository.buscarSugestoes(padrao, PageRequest.of(0, 5));
    }
}
