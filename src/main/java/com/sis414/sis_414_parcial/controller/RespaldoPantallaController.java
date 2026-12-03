package com.sis414.sis_414_parcial.controller;

import com.sis414.sis_414_parcial.dto.RespaldarRequest;
import com.sis414.sis_414_parcial.dto.RespaldoDto;
import com.sis414.sis_414_parcial.service.RespaldoPantallaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import java.util.Map;

@RestController
@RequestMapping("/api/respaldos")
@Tag(name = "Respaldos BD")
public class RespaldoPantallaController {

    private final RespaldoPantallaService service;

    public RespaldoPantallaController(RespaldoPantallaService service) {
        this.service = service;
    }

    @PostMapping("/respaldar")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Respaldar",
            description = "Registra el respaldo (archivo .zip, dia, hora, usuario, descripcion). Aun no genera el archivo fisico.")
    public Object respaldar(@RequestBody RespaldarRequest req) {
        RespaldoDto guardado = service.respaldar(req);
        return Map.of(
                "mensaje", "Respaldo de base de datos concluido correctamente.",
                "respaldo", guardado
        );
    }
    @PostMapping("/{id}/restaurar")
    @Operation(summary = "Restaurar (pendiente)")
    public void restaurar(@PathVariable Long id) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Restaurar: aun no implementado");
    }

    @PostMapping("/{id}/copiar-a")
    @Operation(summary = "Copiar a ... (pendiente)")
    public void copiarA(@PathVariable Long id) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Copiar a: aun no implementado");
    }

    @PostMapping("/copiar-de")
    @Operation(summary = "Copiar de ... (pendiente)")
    public void copiarDe() {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Copiar de: aun no implementado");
    }

    @DeleteMapping("/{id}/borrar")
    @Operation(summary = "Borrar respaldo", description = "Si confirmado=false cancela el borrado; si confirmado=true elimina el backup.")
    public  Object borrarRespaldo(
            @PathVariable Long id,
            @RequestParam(defaultValue = "true") boolean confirmado) {
        String mensaje = service.borrar(id, confirmado);
        return Map.of("mensaje", mensaje);
    }
}
