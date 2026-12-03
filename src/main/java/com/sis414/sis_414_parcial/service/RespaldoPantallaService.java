package com.sis414.sis_414_parcial.service;

import com.sis414.sis_414_parcial.dto.RespaldarRequest;
import com.sis414.sis_414_parcial.dto.RespaldoDto;
import com.sis414.sis_414_parcial.entity.Respaldo;
import com.sis414.sis_414_parcial.repository.RespaldoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Pantalla ADMINISTRACION DE BACKUPS. Modela la tabla BACKUPS.DBF de VSIAF. */
@Service
public class RespaldoPantallaService {

    private static final ZoneId ZONA_BOLIVIA = ZoneId.of("America/La_Paz");
    private final RespaldoRepository repository;

    public RespaldoPantallaService(RespaldoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public RespaldoDto respaldar(RespaldarRequest req) {
        if (req == null || req.archivo() == null || !req.archivo().trim().toUpperCase().startsWith("VS")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El formato de nombre de archivo debe empezar con VS"
            );
        }

        String archivoLimpio = req.archivo().trim().toUpperCase();
        if (archivoLimpio.length() > 8) {
            archivoLimpio = archivoLimpio.substring(0, 8);
        }

        LocalDateTime now = LocalDateTime.now(ZONA_BOLIVIA);

        Respaldo r = new Respaldo();
        r.setDia(now.toLocalDate());
        r.setHora(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        r.setArchivo(archivoLimpio);

        String desc = (req.descripcion() != null && !req.descripcion().isBlank())
                ? req.descripcion().trim()
                : "Respaldo de base de datos VSIAF";
        r.setObserv(desc);

        String usuario = (req.usuario() != null
                && !req.usuario().isBlank()
                && !"string".equalsIgnoreCase(req.usuario().trim()))
                ? req.usuario().trim()
                : "admin";
        r.setUsuar(usuario.length() > 8 ? usuario.substring(0, 8) : usuario);

        r.setFeult(now.toLocalDate());

        Respaldo guardado = repository.save(r);
        return new RespaldoDto(
                guardado.getDia(),
                guardado.getHora(),
                guardado.getArchivo(),
                guardado.getObserv(),
                guardado.getUsuar(),
                guardado.getFeult(),
                guardado.getId()
        );
    }

        @Transactional
    public String borrar(Long id, boolean confirmado) {
        if (!confirmado) {
            return "Proceso de borrado de copia cancelada";
        }

        Respaldo respaldo = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El respaldo seleccionado no existe"
                ));

        repository.delete(respaldo);
        return "Eliminación del backup concluida correctamente.";
        
    }
}