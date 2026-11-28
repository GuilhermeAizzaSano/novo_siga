package com.novosiga.novosiga.repository;

import com.novosiga.novosiga.dto.SugestaoDTO;
import com.novosiga.novosiga.entity.Professor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProfessorRepository extends JpaRepository<Professor, Integer>, JpaSpecificationExecutor<Professor> {

    @Query("SELECT DISTINCT p.graduacaoProfessor FROM Professor p WHERE p.graduacaoProfessor IS NOT NULL AND p.graduacaoProfessor <> '' ORDER BY p.graduacaoProfessor ASC")
    List<String> findGraduacoesDistintas();

    @Query("""
        SELECT new com.novosiga.novosiga.dto.SugestaoDTO(
            p.idProfessor,
            p.nomeProfessor,
            CONCAT('CPF: ', p.cpfProfessor),
            p.graduacaoProfessor
        )
        FROM Professor p
        WHERE LOWER(p.nomeProfessor) LIKE :padrao
           OR LOWER(p.cpfProfessor) LIKE :padrao
           OR LOWER(p.graduacaoProfessor) LIKE :padrao
        ORDER BY p.nomeProfessor ASC
    """)
    List<SugestaoDTO> buscarSugestoes(@Param("padrao") String padrao, Pageable pageable);
}
