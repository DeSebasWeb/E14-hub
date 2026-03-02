package com.tyse.e14_hub.infrastructure.adapter.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "e14_no_resuelto")
public class E14NoResueltoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "e14_name", nullable = false, unique = true, length = 200)
    private String e14Name;

    @Column(name = "cod_depto", length = 10)
    private String codDepto;

    @Column(name = "cod_mipio", length = 10)
    private String codMipio;

    @Column(name = "zona", length = 10)
    private String zona;

    @Column(name = "puesto", length = 10)
    private String puesto;

    @Column(name = "mesa", length = 10)
    private String mesa;

    @Column(name = "partido", length = 100)
    private String partido;

    @Column(name = "motivo", nullable = false, length = 100)
    private String motivo;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getE14Name() { return e14Name; }
    public void setE14Name(String e14Name) { this.e14Name = e14Name; }
    public String getCodDepto() { return codDepto; }
    public void setCodDepto(String codDepto) { this.codDepto = codDepto; }
    public String getCodMipio() { return codMipio; }
    public void setCodMipio(String codMipio) { this.codMipio = codMipio; }
    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }
    public String getPuesto() { return puesto; }
    public void setPuesto(String puesto) { this.puesto = puesto; }
    public String getMesa() { return mesa; }
    public void setMesa(String mesa) { this.mesa = mesa; }
    public String getPartido() { return partido; }
    public void setPartido(String partido) { this.partido = partido; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }
}
