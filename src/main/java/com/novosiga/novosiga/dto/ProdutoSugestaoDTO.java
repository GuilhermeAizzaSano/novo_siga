package com.novosiga.novosiga.dto;

import java.math.BigDecimal;

public record ProdutoSugestaoDTO(
        Integer idProduto,
        String descricao,
        String marca,
        String modelo,
        BigDecimal valor,
        boolean temImagem
) {
}
