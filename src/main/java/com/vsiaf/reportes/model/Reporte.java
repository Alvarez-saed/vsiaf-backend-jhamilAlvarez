package com.vsiaf.reportes.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/** Una fila de reports.dbf del vSIAF: REPORTNAME, CONTENTS, MODTYPE, NOTES y las etiquetas CB1..CB28. */
@Entity
@Table(name = "rep_reporte")
public class Reporte {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "report_name", nullable = false, length = 40)
    private String reportName;
    @Column(length = 200)
    private String contents;
    @Column(name = "mod_type", length = 40)
    private String modType;
    @Column(length = 255)
    private String notes;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "rep_reporte_columna", joinColumns = @JoinColumn(name = "reporte_id"))
    @OrderColumn(name = "orden")
    @Column(name = "etiqueta", length = 100)
    private List<String> columnas = new ArrayList<>();

    protected Reporte() {}

    public Reporte(String reportName, String contents, String modType, String notes, List<String> columnas) {
        this.reportName = reportName;
        this.contents = contents;
        this.modType = modType;
        this.notes = notes;
        this.columnas = new ArrayList<>(columnas);
    }

    public Long getId() { return id; }
    public String getReportName() { return reportName; }
    public String getContents() { return contents; }
    public String getModType() { return modType; }
    public String getNotes() { return notes; }
    public List<String> getColumnas() { return columnas; }
}