package com.sis414.sis_414_parcial.dto;

public record RespaldarRequest(
        String archivo,
        String usuario,
        String descripcion
) {}