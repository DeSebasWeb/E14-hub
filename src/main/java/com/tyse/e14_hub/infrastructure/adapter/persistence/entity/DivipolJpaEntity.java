package com.tyse.e14_hub.infrastructure.adapter.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "divipol")
public class DivipolJpaEntity {

    @Id
    @Column(name = "iddivipol")
    private Integer idDivipol;

    @Column(name = "clase", nullable = false)
    private char clase;

    @Column(name = "coddepto", nullable = false)
    private int codDepto;

    @Column(name = "codmipio", nullable = false)
    private int codMipio;

    @Column(name = "codzona", nullable = false)
    private int codZona;

    @Column(name = "codpuesto", nullable = false, length = 2)
    private String codPuesto;

    @Column(name = "nomdepto", length = 50)
    private String nomDepto;

    @Column(name = "nommipio", length = 50)
    private String nomMipio;

    @Column(name = "nompuesto", length = 100)
    private String nomPuesto;

    @Column(name = "nummesas")
    private Integer numMesas;

    @Column(name = "potfemenino")
    private Integer potFemenino;

    @Column(name = "potmasculino")
    private Integer potMasculino;

    @Column(name = "pottotal")
    private Integer potTotal;

    @Column(name = "jal")
    private Integer jal;

    @Column(name = "nomjal", length = 30)
    private String nomJal;

    @Column(name = "indicador")
    private Integer indicador;

    @Column(name = "expandida")
    private Integer expandida;

    @Column(name = "direccion", length = 60)
    private String direccion;

    @Column(name = "cordenadas", columnDefinition = "point", insertable = false, updatable = false)
    private Object cordenadas;

    @Column(name = "search_vector", columnDefinition = "tsvector", insertable = false, updatable = false)
    private Object searchVector;

    public Integer getIdDivipol() { return idDivipol; }
    public char getClase() { return clase; }
    public int getCodDepto() { return codDepto; }
    public int getCodMipio() { return codMipio; }
    public int getCodZona() { return codZona; }
    public String getCodPuesto() { return codPuesto; }
    public String getNomDepto() { return nomDepto; }
    public String getNomMipio() { return nomMipio; }
    public String getNomPuesto() { return nomPuesto; }
    public Integer getNumMesas() { return numMesas; }
    public Integer getPotFemenino() { return potFemenino; }
    public Integer getPotMasculino() { return potMasculino; }
    public Integer getPotTotal() { return potTotal; }
    public Integer getJal() { return jal; }
    public String getNomJal() { return nomJal; }
    public Integer getIndicador() { return indicador; }
    public Integer getExpandida() { return expandida; }
    public String getDireccion() { return direccion; }
}
