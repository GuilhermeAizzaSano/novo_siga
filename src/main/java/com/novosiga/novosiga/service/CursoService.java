package com.novosiga.novosiga.service;

import com.novosiga.novosiga.dto.SugestaoDTO;
import com.novosiga.novosiga.entity.Curso;
import com.novosiga.novosiga.repository.CursoRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CursoService {

    @Autowired
    private CursoRepository cursoRepository;

    @Transactional
    public Curso save(Curso curso) {
        return cursoRepository.save(curso);
    }

    @Transactional(readOnly = true)
    public List<Curso> findAll() {
        return cursoRepository.findAll();
    }

    @Transactional
    public void deleteById(Integer id) {
        cursoRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Curso findByIdCurso(Integer id) {
        return cursoRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Curso> buscarComFiltros(String termo, Integer minCarga, Integer maxCarga) {
        Integer min = (minCarga != null && minCarga >= 0) ? minCarga : null;
        Integer max = (maxCarga != null && maxCarga >= 0) ? maxCarga : null;

        if (min != null && max != null && min > max) {
            Integer temp = min;
            min = max;
            max = temp;
        }

        Integer minEfetivo = min;
        Integer maxEfetivo = max;

        Specification<Curso> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (termo != null && !termo.isBlank()) {
                String padrao = "%" + termo.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("nomeCurso")), padrao),
                        cb.like(cb.lower(root.get("descricaoCurso")), padrao)
                ));
            }

            if (minEfetivo != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("cargaHorariaCurso"), minEfetivo));
            }

            if (maxEfetivo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("cargaHorariaCurso"), maxEfetivo));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };

        return cursoRepository.findAll(spec, Sort.by("nomeCurso").ascending());
    }

    @Transactional(readOnly = true)
    public List<SugestaoDTO> buscarSugestoes(String termo) {
        if (termo == null || termo.trim().length() < 2) {
            return List.of();
        }
        String padrao = "%" + termo.trim().toLowerCase() + "%";
        return cursoRepository.buscarSugestoes(padrao, PageRequest.of(0, 5));
    }
}
