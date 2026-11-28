package com.sis414.sis_414_parcial.dto;

import java.time.LocalDate;

public record RespaldoDto(
    LocalDate dia,
    String hora,
    String archivo,
    String observ,
    String usuar,
    LocalDate feult,
    Long id
) {}