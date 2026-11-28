package com.sis414.sis_414_parcial.service;

import com.sis414.sis_414_parcial.dto.RespaldarRequest;
import com.sis414.sis_414_parcial.dto.RespaldoDto;
import com.sis414.sis_414_parcial.entity.Respaldo;
import com.sis414.sis_414_parcial.repository.RespaldoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        LocalDateTime now = LocalDateTime.now(ZONA_BOLIVIA);

        Respaldo r = new Respaldo();
        r.setDia(now.toLocalDate());
        r.setHora(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        r.setArchivo("VS" + now.format(DateTimeFormatter.ofPattern("HHmmss")));

        String desc = (req != null && req.descripcion() != null && !req.descripcion().isBlank())
                ? req.descripcion().trim()
                : "Respaldo de base de datos VSIAF";
        r.setObserv(desc);

        String usuario = (req != null && req.usuario() != null && !req.usuario().isBlank())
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
}
