package com.novosiga.novosiga.service;

import com.novosiga.novosiga.dto.SugestaoDTO;
import com.novosiga.novosiga.entity.Professor;
import com.novosiga.novosiga.repository.ProfessorRepository;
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
public class ProfessorService {

    @Autowired
    private ProfessorRepository professorRepository;

    @Transactional
    public Professor save(Professor professor) {
        return professorRepository.save(professor);
    }

    @Transactional(readOnly = true)
    public List<Professor> findAll() {
        return professorRepository.findAll();
    }

    @Transactional
    public void deleteById(Integer id) {
        professorRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Professor findByIdProfessor(Integer id) {
        return professorRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Professor> buscarComFiltros(String termo, String graduacao) {
        Specification<Professor> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (termo != null && !termo.isBlank()) {
                String padrao = "%" + termo.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("nomeProfessor")), padrao),
                        cb.like(cb.lower(root.get("cpfProfessor")), padrao),
                        cb.like(cb.lower(root.get("graduacaoProfessor")), padrao)
                ));
            }

            if (graduacao != null && !graduacao.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("graduacaoProfessor")), graduacao.trim().toLowerCase()));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };

        return professorRepository.findAll(spec, Sort.by("nomeProfessor").ascending());
    }

    @Transactional(readOnly = true)
    public List<String> listarGraduacoes() {
        return professorRepository.findGraduacoesDistintas();
    }

    @Transactional(readOnly = true)
    public List<SugestaoDTO> buscarSugestoes(String termo) {
        if (termo == null || termo.trim().length() < 2) {
            return List.of();
        }
        String padrao = "%" + termo.trim().toLowerCase() + "%";
        return professorRepository.buscarSugestoes(padrao, PageRequest.of(0, 5));
    }
}
