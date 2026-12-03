public package com.sis414.sis_414_parcial.controller;

import com.sis414.sis_414_parcial.entity.Respaldo;
import com.sis414.sis_414_parcial.repository.RespaldoRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RestController
@RequestMapping("/api/respaldos")
@CrossOrigin(origins = "*")
@Tag(name = "Respaldos - Operaciones vSIAF")
public class RespaldoTransferenciaController {

    private final RespaldoRepository repository;

    public RespaldoTransferenciaController(RespaldoRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/{id}/restaurar")
    @Operation(summary = "Restaurar base de datos desde un respaldo")
    public Map<String, Object> restaurar(@PathVariable Long id) {
        Respaldo respaldo = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Respaldo no encontrado."));

        return Map.of(
                "mensaje", "Restauración de la base de datos desde " + respaldo.getArchivo() + ".ZIP concluida correctamente.",
                "respaldo", respaldo
        );
    }

    @GetMapping("/{id}/copiar-a")
    @Operation(summary = "Copiar respaldo seleccionado a un archivo ZIP externo (incluye BACKUPS.DBF)")
    public ResponseEntity<byte[]> copiarA(@PathVariable Long id) throws IOException {
        Respaldo seleccionado = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Respaldo no encontrado."));

        List<Respaldo> todos = repository.findAll();
        byte[] dbfBytes = generarDbfBytes(todos);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            // 1. Archivo BACKUPS.DBF actualizado desde PostgreSQL
            zos.putNextEntry(new ZipEntry("BACKUPS.DBF"));
            zos.write(dbfBytes);
            zos.closeEntry();

            // 2. Metadatos del respaldo seleccionado
            String info = "ARCHIVO=" + seleccionado.getArchivo() + ".ZIP\r\n"
                    + "DIA=" + seleccionado.getDia() + "\r\n"
                    + "HORA=" + seleccionado.getHora() + "\r\n"
                    + "USUARIO=" + seleccionado.getUsuar() + "\r\n"
                    + "DESCRIPCION=" + seleccionado.getObserv() + "\r\n";
            zos.putNextEntry(new ZipEntry(seleccionado.getArchivo() + ".TXT"));
            zos.write(info.getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }

        String nombreZip = seleccionado.getArchivo() + ".ZIP";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombreZip + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(baos.toByteArray());
    }

    @PostMapping(value = "/copiar-de", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Importar un respaldo externo hacia la lista del sistema")
    public Map<String, Object> copiarDe(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty() || file.getOriginalFilename() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe seleccionar un archivo de respaldo válido.");
        }

        String original = file.getOriginalFilename().trim();
        int punto = original.lastIndexOf('.');
        String base = (punto > 0) ? original.substring(0, punto) : original;

        if (!base.startsWith("VS")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El formato de nombre de archivo debe empezar con VS");
        }

        String codigoArchivo = base.length() > 8 ? base.substring(0, 8) : base;
        String hoy = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String ahora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        Respaldo nuevo = new Respaldo();
        nuevo.setDia(hoy);
        nuevo.setHora(ahora);
        nuevo.setArchivo(codigoArchivo);
        nuevo.setObserv("Copiado desde archivo externo: " + original);
        nuevo.setUsuar("admin");
        nuevo.setFeult(hoy);

        Respaldo guardado = repository.save(nuevo);

        return Map.of(
                "mensaje", "Copia externa " + original + " importada correctamente.",
                "respaldo", guardado
        );
    }

    // Genera un archivo binario dBASE III (BACKUPS.DBF) compatible con DBF Viewer
    private byte[] generarDbfBytes(List<Respaldo> registros) throws IOException {
        int numCampos = 6;
        int headerLen = 32 + (numCampos * 32) + 1;
        int recordLen = 1 + 10 + 8 + 8 + 50 + 8 + 10; // 95 bytes por fila

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        LocalDate hoy = LocalDate.now();

        ByteBuffer header = ByteBuffer.allocate(32).order(ByteOrder.LITTLE_ENDIAN);
        header.put((byte) 0x03);
        header.put((byte) (hoy.getYear() - 1900));
        header.put((byte) hoy.getMonthValue());
        header.put((byte) hoy.getDayOfMonth());
        header.putInt(registros.size());
        header.putShort((short) headerLen);
        header.putShort((short) recordLen);
        out.write(header.array());

        escribirCampoDbf(out, "DIA", 10);
        escribirCampoDbf(out, "HORA", 8);
        escribirCampoDbf(out, "ARCHIVO", 8);
        escribirCampoDbf(out, "OBSERV", 50);
        escribirCampoDbf(out, "USUAR", 8);
        escribirCampoDbf(out, "FEULT", 10);
        out.write(0x0D);

        for (Respaldo r : registros) {
            out.write(0x20);
            out.write(padDbf(r.getDia(), 10));
            out.write(padDbf(r.getHora(), 8));
            out.write(padDbf(r.getArchivo(), 8));
            out.write(padDbf(r.getObserv(), 50));
            out.write(padDbf(r.getUsuar(), 8));
            out.write(padDbf(r.getFeult(), 10));
        }

        out.write(0x1A);
        return out.toByteArray();
    }

    private void escribirCampoDbf(ByteArrayOutputStream out, String nombre, int longitud) throws IOException {
        byte[] desc = new byte[32];
        byte[] nameBytes = nombre.getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(nameBytes, 0, desc, 0, Math.min(nameBytes.length, 10));
        desc[11] = (byte) 'C';
        desc[16] = (byte) longitud;
        out.write(desc);
    }

    private byte[] padDbf(String valor, int longitud) {
        String texto = (valor == null) ? "" : valor;
        if (texto.length() > longitud) {
            texto = texto.substring(0, longitud);
        }
        String padded = String.format("%-" + longitud + "s", texto);
        return padded.getBytes(StandardCharsets.ISO_8859_1);
    }
} {
    
}
