package com.vsiaf.reportes.service;

import com.vsiaf.reportes.dto.ReporteCatalogo;
import com.vsiaf.reportes.dto.ReporteDbf;
import com.vsiaf.reportes.model.Reporte;
import com.vsiaf.reportes.repository.ReporteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Transactional(readOnly = true)
public class CatalogoService {

    private static final Pattern REP = Pattern.compile("(?i)rep(\\d+)");

    private final ReporteRepository repo;

    public CatalogoService(ReporteRepository repo) {
        this.repo = repo;
    }

    /** Lista del cuadro "Reportes": un renglon por reporte repN (prefiere la fila Calcula del DBF). */
    public List<ReporteCatalogo> catalogo() {
        Map<Integer, Reporte> porNumero = new TreeMap<>();
        for (Reporte r : repo.findAllByOrderByIdAsc()) {
            String tipo = r.getModType() == null ? "" : r.getModType().trim();
            Matcher m = REP.matcher(r.getReportName() == null ? "" : r.getReportName().trim());
            if (!m.matches()) continue;
            int n = Integer.parseInt(m.group(1));
            if (tipo.equalsIgnoreCase("Calcula")) {
                porNumero.put(n, r);
            } else if (tipo.equalsIgnoreCase("Activfij")) {
                porNumero.putIfAbsent(n, r);
            }
        }
        return porNumero.entrySet().stream()
                .map(e -> new ReporteCatalogo("rep" + e.getKey(), e.getValue().getContents()))
                .toList();
    }

    /** Tabla completa de reports.dbf, tal cual esta en la base de datos. */
    public List<ReporteDbf> tablaDbf() {
        return repo.findAllByOrderByIdAsc().stream()
                .map(r -> new ReporteDbf(r.getId(), r.getReportName(), r.getContents(), r.getModType(),
                        r.getNotes(), List.copyOf(r.getColumnas())))
                .toList();
    }
}