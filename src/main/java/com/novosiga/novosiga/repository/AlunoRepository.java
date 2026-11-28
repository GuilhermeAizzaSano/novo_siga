package com.novosiga.novosiga.repository;

import com.novosiga.novosiga.dto.AlunoCursoDTO;
import com.novosiga.novosiga.dto.SugestaoDTO;
import com.novosiga.novosiga.entity.Aluno;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AlunoRepository extends JpaRepository<Aluno, Integer>, JpaSpecificationExecutor<Aluno> {

    @Query("""
        select new com.novosiga.novosiga.dto.AlunoCursoDTO(
            a.nomeAluno,
            c.nomeCurso
            )
            from Aluno a
            join a.curso c
            order by c.nomeCurso, a.nomeAluno
    """)
    List<AlunoCursoDTO> findAlunosComCursos();

    @Query("SELECT DISTINCT a.estadoAluno FROM Aluno a WHERE a.estadoAluno IS NOT NULL AND a.estadoAluno <> '' ORDER BY a.estadoAluno ASC")
    List<String> findEstadosDistintos();

    @Query("""
        SELECT new com.novosiga.novosiga.dto.SugestaoDTO(
            a.idAluno,
            a.nomeAluno,
            CONCAT(a.cpfAluno, ' • ', a.cidadeAluno, '/', a.estadoAluno),
            COALESCE(c.nomeCurso, 'Sem curso'),
            CASE WHEN a.fotoAluno IS NOT NULL THEN true ELSE false END,
            '/alunos/foto/'
        )
        FROM Aluno a
        LEFT JOIN a.curso c
        WHERE LOWER(a.nomeAluno) LIKE :padrao
           OR LOWER(a.cpfAluno) LIKE :padrao
           OR LOWER(a.cidadeAluno) LIKE :padrao
        ORDER BY a.nomeAluno ASC
    """)
    List<SugestaoDTO> buscarSugestoes(@Param("padrao") String padrao, Pageable pageable);
}
