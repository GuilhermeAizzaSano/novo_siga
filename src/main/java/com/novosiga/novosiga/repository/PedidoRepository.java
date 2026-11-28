package com.novosiga.novosiga.repository;

import com.novosiga.novosiga.entity.Pedido;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Integer>, JpaSpecificationExecutor<Pedido> {

    @Query("""
        SELECT p
        FROM Pedido p
        LEFT JOIN FETCH p.aluno a
        WHERE LOWER(a.nomeAluno) LIKE :padrao
           OR LOWER(a.cpfAluno) LIKE :padrao
        ORDER BY p.dataPedido DESC, p.idPedido DESC
    """)
    List<Pedido> buscarSugestoes(@Param("padrao") String padrao, Pageable pageable);
}
