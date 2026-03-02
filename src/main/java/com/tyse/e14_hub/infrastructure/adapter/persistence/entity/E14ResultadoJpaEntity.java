package com.tyse.e14_hub.infrastructure.adapter.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "e14_resultado")
public class E14ResultadoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "e14_name", nullable = false, unique = true, length = 200)
    private String e14Name;

    @Column(name = "mesa_id", nullable = false)
    private Long mesaId;

    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo;

    @Column(name = "partido", length = 100)
    private String partido;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "RECIBIDO";

    @Column(name = "recibido_at", nullable = false)
    private LocalDateTime recibidoAt;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "last_modified_date", nullable = false)
    private LocalDateTime lastModifiedDate;

    public E14ResultadoJpaEntity() {}

    // Getters y setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getE14Name() { return e14Name; }
    public void setE14Name(String e14Name) { this.e14Name = e14Name; }

    public Long getMesaId() { return mesaId; }
    public void setMesaId(Long mesaId) { this.mesaId = mesaId; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getPartido() { return partido; }
    public void setPartido(String partido) { this.partido = partido; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getRecibidoAt() { return recibidoAt; }
    public void setRecibidoAt(LocalDateTime recibidoAt) { this.recibidoAt = recibidoAt; }

    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

    public LocalDateTime getLastModifiedDate() { return lastModifiedDate; }
    public void setLastModifiedDate(LocalDateTime lastModifiedDate) { this.lastModifiedDate = lastModifiedDate; }
}
