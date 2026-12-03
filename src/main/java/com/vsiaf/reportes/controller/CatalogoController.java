package com.vsiaf.reportes.controller;

import com.vsiaf.reportes.dto.ReporteCatalogo;
import com.vsiaf.reportes.dto.ReporteDbf;
import com.vsiaf.reportes.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reportes/catalogo")
@Tag(name = "Catalogo de Reportes", description = "Reportes del vSIAF guardados en base de datos (tabla reports.dbf)")
public class CatalogoController {

    private final CatalogoService service;

    public CatalogoController(CatalogoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "CATALOGO - Lista de reportes (rep1, rep2, ...)")
    public List<ReporteCatalogo> catalogo() {
        return service.catalogo();
    }

    @GetMapping("/dbf")
    @Operation(summary = "CATALOGO - Tabla completa de reports.dbf")
    public List<ReporteDbf> tablaDbf() {
        return service.tablaDbf();
    }
}