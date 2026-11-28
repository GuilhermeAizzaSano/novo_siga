package com.novosiga.novosiga.dto;

public record SugestaoDTO(
        Integer id,
        String titulo,
        String subtitulo,
        String destaque,
        String urlImagem
) {
    public SugestaoDTO(Integer id, String titulo, String subtitulo, String destaque) {
        this(id, titulo, subtitulo, destaque, null);
    }

    public SugestaoDTO(Integer id, String titulo, String subtitulo, String destaque, boolean temFoto, String prefixoFoto) {
        this(id, titulo, subtitulo, destaque, temFoto ? prefixoFoto + id : null);
    }
}
