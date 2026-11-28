package com.novosiga.novosiga.service;

import com.novosiga.novosiga.dto.AlunoCursoDTO;
import com.novosiga.novosiga.dto.SugestaoDTO;
import com.novosiga.novosiga.entity.Aluno;
import com.novosiga.novosiga.repository.AlunoRepository;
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
public class AlunoService {

    @Autowired
    private AlunoRepository alunoRepository;

    @Transactional
    public Aluno save(Aluno aluno) {
        return alunoRepository.save(aluno);
    }

    @Transactional(readOnly = true)
    public List<Aluno> findAll() {
        return alunoRepository.findAll();
    }

    @Transactional
    public void deleteById(Integer id) {
        alunoRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Aluno findByIdAluno(Integer id) {
        return alunoRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<AlunoCursoDTO> listarAlunosPorCurso() {
        return alunoRepository.findAlunosComCursos();
    }

    @Transactional(readOnly = true)
    public List<Aluno> buscarComFiltros(String termo, Integer cursoId, String estado) {
        Specification<Aluno> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (termo != null && !termo.isBlank()) {
                String padrao = "%" + termo.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("nomeAluno")), padrao),
                        cb.like(cb.lower(root.get("cpfAluno")), padrao),
                        cb.like(cb.lower(root.get("cidadeAluno")), padrao)
                ));
            }

            if (cursoId != null) {
                predicates.add(cb.equal(root.get("curso").get("idCurso"), cursoId));
            }

            if (estado != null && !estado.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("estadoAluno")), estado.trim().toLowerCase()));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };

        return alunoRepository.findAll(spec, Sort.by("nomeAluno").ascending());
    }

    @Transactional(readOnly = true)
    public List<String> listarEstados() {
        return alunoRepository.findEstadosDistintos();
    }

    @Transactional(readOnly = true)
    public List<SugestaoDTO> buscarSugestoes(String termo) {
        if (termo == null || termo.trim().length() < 2) {
            return List.of();
        }
        String padrao = "%" + termo.trim().toLowerCase() + "%";
        return alunoRepository.buscarSugestoes(padrao, PageRequest.of(0, 5));
    }
}
