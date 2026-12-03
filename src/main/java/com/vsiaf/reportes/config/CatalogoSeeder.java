package com.vsiaf.reportes.config;

import com.vsiaf.reportes.model.Reporte;
import com.vsiaf.reportes.repository.ReporteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Carga la tabla de reportes (reports.dbf) si esta vacia. Es seguro ejecutarlo varias veces. */
@Component
public class CatalogoSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CatalogoSeeder.class);

    private final ReporteRepository repo;

    public CatalogoSeeder(ReporteRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) throws Exception {
        if (repo.count() > 0) return;

        ClassPathResource csv = new ClassPathResource("reports.csv");
        if (csv.exists()) {
            int n = importarCsv(csv);
            log.info("Catalogo de reportes: {} registros importados de reports.csv", n);
            if (n > 0) return;
        }
        sembrarBasico();
        log.info("Catalogo de reportes: cargados los 17 reportes basicos (no se encontro reports.csv)");
    }

    private int importarCsv(ClassPathResource recurso) throws Exception {
        byte[] bytes = recurso.getInputStream().readAllBytes();
        String texto = new String(bytes, StandardCharsets.UTF_8);
        if (texto.contains("\uFFFD")) texto = new String(bytes, Charset.forName("windows-1252"));
        if (texto.startsWith("\uFEFF")) texto = texto.substring(1);

        String[] lineas = texto.split("\\r?\\n");
        if (lineas.length < 2) return 0;

        char sep = cuenta(lineas[0], ';') > cuenta(lineas[0], ',') ? ';' : ',';
        List<String> cab = parsear(lineas[0], sep).stream().map(s -> s.trim().toUpperCase()).toList();
        int iNombre = cab.indexOf("REPORTNAME");
        int iCont = cab.indexOf("CONTENTS");
        int iMod = cab.indexOf("MODTYPE");
        int iNotes = cab.indexOf("NOTES");
        if (iNombre < 0) return 0;

        List<Integer> iCb = new ArrayList<>();
        for (int k = 1; cab.contains("CB" + k); k++) iCb.add(cab.indexOf("CB" + k));

        List<Reporte> lista = new ArrayList<>();
        for (int i = 1; i < lineas.length; i++) {
            if (lineas[i].isBlank()) continue;
            List<String> c = parsear(lineas[i], sep);
            String nombre = valor(c, iNombre);
            if (nombre.isBlank()) continue;
            List<String> cols = new ArrayList<>();
            for (int idx : iCb) cols.add(valor(c, idx));
            while (!cols.isEmpty() && cols.get(cols.size() - 1).isBlank()) cols.remove(cols.size() - 1);
            lista.add(new Reporte(nombre, valor(c, iCont), valor(c, iMod), valor(c, iNotes), cols));
        }
        repo.saveAll(lista);
        return lista.size();
    }

    private void sembrarBasico() {
        String[][] base = {
                {"rep1", "Inventario ordenado por Código de Activo"},
                {"rep2", "Inventario ordenado por Grupo Contable"},
                {"rep3", "Inventario ordenado por Grupo y Auxiliar Contable"},
                {"rep4", "Inventario ordenado por Oficina"},
                {"rep5", "Inventario ordenado por Oficina y Responsable"},
                {"rep6", "Resumen de Activos Fijos por Grupo"},
                {"rep7", "Detalle de Responsables por Oficina"},
                {"rep8", "Reporte de Transferencia de Activos"},
                {"rep9", "Reporte Historico de Activos dados de Baja"},
                {"rep10", "Inventario de Activos Fijos por Grupo Contable"},
                {"rep11", "Reporte de Indices UFV"},
                {"rep12", "Reporte Historico de Activos Revaluados"},
                {"rep13", "Asignacion Individual de Bienes"},
                {"rep14", "Reporte de Bajas por Error de Transcripción"},
                {"rep15", "Resumen de Activos Fijos Ordenado por Grupo"},
                {"rep16", "Acta de Devolucion de Bienes"},
                {"rep17", "Inventario ordenado por Grupo Contable y Organismo"},
        };
        for (String[] r : base) {
            repo.save(new Reporte(r[0], r[1], "Activfij", null, List.of()));
        }
    }

    private static int cuenta(String s, char c) {
        return (int) s.chars().filter(ch -> ch == c).count();
    }

    private static String valor(List<String> c, int i) {
        return (i < 0 || i >= c.size()) ? "" : c.get(i).trim();
    }

    private static List<String> parsear(String linea, char sep) {
        List<String> out = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean comillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char ch = linea.charAt(i);
            if (ch == '"') {
                if (comillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    sb.append('"');
                    i++;
                } else {
                    comillas = !comillas;
                }
            } else if (ch == sep && !comillas) {
                out.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(ch);
            }
        }
        out.add(sb.toString());
        return out;
    }
}