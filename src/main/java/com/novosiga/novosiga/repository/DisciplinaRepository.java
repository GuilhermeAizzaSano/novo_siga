package com.novosiga.novosiga.repository;

import com.novosiga.novosiga.dto.SugestaoDTO;
import com.novosiga.novosiga.entity.Disciplina;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DisciplinaRepository extends JpaRepository<Disciplina, Integer>, JpaSpecificationExecutor<Disciplina> {

    @Query("""
        SELECT new com.novosiga.novosiga.dto.SugestaoDTO(
            d.idDisciplina,
            d.nomeDisciplina,
            CONCAT('Sigla: ', d.siglaDisciplina),
            CONCAT(CAST(d.cargaHorariaDisciplina AS string), ' h')
        )
        FROM Disciplina d
        WHERE LOWER(d.nomeDisciplina) LIKE :padrao
           OR LOWER(d.siglaDisciplina) LIKE :padrao
        ORDER BY d.nomeDisciplina ASC
    """)
    List<SugestaoDTO> buscarSugestoes(@Param("padrao") String padrao, Pageable pageable);
}
