package com.softwareventas.api.controlador;

import com.softwareventas.api.servicio.ReportesService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','VENDEDOR','ALMACEN')")
public class ReportesController {

    @Autowired
    private ReportesService reportesService;

    @GetMapping("/ventas/excel")
    public ResponseEntity<byte[]> descargarReporteVentasExcel(
            @RequestParam String inicio,
            @RequestParam String fin) {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        LocalDateTime fechaInicio = LocalDateTime.parse(inicio, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        LocalDateTime fechaFin = LocalDateTime.parse(fin, DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        byte[] excel = reportesService.generarReporteVentasExcel(fechaInicio, fechaFin);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "reporte_ventas_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx");

        return ResponseEntity.ok().headers(headers).body(excel);
    }

    @GetMapping("/compras/excel")
    public ResponseEntity<byte[]> descargarReporteComprasExcel(
            @RequestParam String inicio,
            @RequestParam String fin) {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        LocalDateTime fechaInicio = LocalDateTime.parse(inicio, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        LocalDateTime fechaFin = LocalDateTime.parse(fin, DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        byte[] excel = reportesService.generarReporteComprasExcel(fechaInicio, fechaFin);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "reporte_compras_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx");

        return ResponseEntity.ok().headers(headers).body(excel);
    }

    @GetMapping("/stock/excel")
    public ResponseEntity<byte[]> descargarReporteStockExcel() {
        byte[] excel = reportesService.generarReporteStockExcel();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "reporte_stock_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx");

        return ResponseEntity.ok().headers(headers).body(excel);
    }

    @GetMapping("/clientes/excel")
    public ResponseEntity<byte[]> descargarReporteClientesExcel() {
        byte[] excel = reportesService.generarReporteClientesExcel();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "reporte_clientes_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx");

        return ResponseEntity.ok().headers(headers).body(excel);
    }

    @GetMapping("/kardex/excel")
    public ResponseEntity<byte[]> descargarKardexExcel(
            @RequestParam Integer idProducto,
            @RequestParam String inicio,
            @RequestParam String fin) {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        LocalDateTime fechaInicio = LocalDateTime.parse(inicio, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        LocalDateTime fechaFin = LocalDateTime.parse(fin, DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        byte[] excel = reportesService.generarKardexExcel(idProducto, fechaInicio, fechaFin);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "kardex_" + idProducto + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx");

        return ResponseEntity.ok().headers(headers).body(excel);
    }
}
