package com.sis414.sis_414_parcial.controller;

import com.sis414.sis_414_parcial.dto.RespaldoDto;
import com.sis414.sis_414_parcial.service.RespaldoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/respaldos")
@Tag(name = "Respaldos BD")
public class RespaldoController {

    private final RespaldoService service;

    public RespaldoController(RespaldoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Respaldo - Listar")
    public List<RespaldoDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Respaldo - Obtener por id")
    public RespaldoDto findById(@PathVariable Long id) {
        return service.findById(id);
    }
    
}
