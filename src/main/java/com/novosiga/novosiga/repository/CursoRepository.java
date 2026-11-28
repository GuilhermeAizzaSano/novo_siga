package com.novosiga.novosiga.repository;

import com.novosiga.novosiga.dto.SugestaoDTO;
import com.novosiga.novosiga.entity.Curso;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CursoRepository extends JpaRepository<Curso, Integer>, JpaSpecificationExecutor<Curso> {

    @Query("""
        SELECT new com.novosiga.novosiga.dto.SugestaoDTO(
            c.idCurso,
            c.nomeCurso,
            c.descricaoCurso,
            CONCAT(CAST(c.cargaHorariaCurso AS string), ' h')
        )
        FROM Curso c
        WHERE LOWER(c.nomeCurso) LIKE :padrao
           OR LOWER(c.descricaoCurso) LIKE :padrao
        ORDER BY c.nomeCurso ASC
    """)
    List<SugestaoDTO> buscarSugestoes(@Param("padrao") String padrao, Pageable pageable);
}
