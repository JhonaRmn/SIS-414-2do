package com.sis414.sis_414_parcial.service;

import com.sis414.sis_414_parcial.dto.RespaldarRequest;
import com.sis414.sis_414_parcial.dto.RespaldoDto;
import com.sis414.sis_414_parcial.entity.Respaldo;
import com.sis414.sis_414_parcial.repository.RespaldoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Pantalla ADMINISTRACION DE BACKUPS. Solo registra el respaldo (archivo .zip, dia, hora, usuario, descripcion). */
@Service
public class RespaldoPantallaService {

    private final RespaldoRepository repository;

    public RespaldoPantallaService(RespaldoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public RespaldoDto respaldar(RespaldarRequest req) {
        LocalDateTime now = LocalDateTime.now();
        Respaldo r = new Respaldo();
        r.setDia(now.toLocalDate());
        r.setHora(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        r.setArchivo(now.format(DateTimeFormatter.ofPattern("yyMMddHHmmss")));

        String desc = (req != null && req.descripcion() != null && !req.descripcion().isBlank())
                ? req.descripcion()
                : "Copia de seguridad VSIAF";
        r.setObserv(desc);

        String usuario = (req != null && req.usuario() != null && !req.usuario().isBlank())
                ? req.usuario()
                : "admin";
        r.setUsuar(usuario.length() > 8 ? usuario.substring(0, 8) : usuario);

        r.setFeult(now.toLocalDate());
        Respaldo g = repository.save(r);

        return new RespaldoDto(
                g.getDia(),
                g.getHora(),
                g.getArchivo(),
                g.getObserv(),
                g.getUsuar(),
                g.getFeult(),
                g.getId()
        );
    }
}
