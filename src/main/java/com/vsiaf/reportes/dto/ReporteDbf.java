package com.vsiaf.reportes.dto;

import java.util.List;

public record ReporteDbf(Long id, String reportName, String contents, String modType,
                         String notes, List<String> columnas) {
}