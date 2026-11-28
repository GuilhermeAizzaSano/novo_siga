package com.novosiga.novosiga.service;

import com.novosiga.novosiga.dto.SugestaoDTO;
import com.novosiga.novosiga.entity.Disciplina;
import com.novosiga.novosiga.repository.DisciplinaRepository;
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
public class DisciplinaService {

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    @Transactional
    public Disciplina save(Disciplina disciplina) {
        return disciplinaRepository.save(disciplina);
    }

    @Transactional(readOnly = true)
    public List<Disciplina> findAll() {
        return disciplinaRepository.findAll();
    }

    @Transactional
    public void deleteById(Integer id) {
        disciplinaRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Disciplina findByIdDisciplina(Integer id) {
        return disciplinaRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Disciplina> buscarComFiltros(String termo, Integer cursoId, Integer professorId,
                                             Integer minCarga, Integer maxCarga) {
        Integer min = (minCarga != null && minCarga >= 0) ? minCarga : null;
        Integer max = (maxCarga != null && maxCarga >= 0) ? maxCarga : null;

        if (min != null && max != null && min > max) {
            Integer temp = min;
            min = max;
            max = temp;
        }

        Integer minEfetivo = min;
        Integer maxEfetivo = max;

        Specification<Disciplina> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (termo != null && !termo.isBlank()) {
                String padrao = "%" + termo.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("nomeDisciplina")), padrao),
                        cb.like(cb.lower(root.get("siglaDisciplina")), padrao)
                ));
            }

            if (cursoId != null) {
                predicates.add(cb.equal(root.get("curso").get("idCurso"), cursoId));
            }

            if (professorId != null) {
                predicates.add(cb.equal(root.get("professor").get("idProfessor"), professorId));
            }

            if (minEfetivo != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("cargaHorariaDisciplina"), minEfetivo));
            }

            if (maxEfetivo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("cargaHorariaDisciplina"), maxEfetivo));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };

        return disciplinaRepository.findAll(spec, Sort.by("nomeDisciplina").ascending());
    }

    @Transactional(readOnly = true)
    public List<SugestaoDTO> buscarSugestoes(String termo) {
        if (termo == null || termo.trim().length() < 2) {
            return List.of();
        }
        String padrao = "%" + termo.trim().toLowerCase() + "%";
        return disciplinaRepository.buscarSugestoes(padrao, PageRequest.of(0, 5));
    }
}
