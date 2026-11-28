package com.novosiga.novosiga.repository;

import com.novosiga.novosiga.dto.ProdutoSugestaoDTO;
import com.novosiga.novosiga.entity.Produto;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Integer>, JpaSpecificationExecutor<Produto> {

    @Query("SELECT DISTINCT p.marca FROM Produto p WHERE p.marca IS NOT NULL AND p.marca <> '' ORDER BY p.marca ASC")
    List<String> findMarcasDistintas();

    @Query("""
        SELECT new com.novosiga.novosiga.dto.ProdutoSugestaoDTO(
            p.idProduto,
            p.descricao,
            p.marca,
            p.modelo,
            p.valor,
            CASE WHEN p.imagem IS NOT NULL THEN true ELSE false END
        )
        FROM Produto p
        WHERE LOWER(p.descricao) LIKE :padrao
           OR LOWER(p.marca) LIKE :padrao
           OR LOWER(p.modelo) LIKE :padrao
        ORDER BY p.descricao ASC
    """)
    List<ProdutoSugestaoDTO> buscarSugestoes(@Param("padrao") String padrao, Pageable pageable);
}
