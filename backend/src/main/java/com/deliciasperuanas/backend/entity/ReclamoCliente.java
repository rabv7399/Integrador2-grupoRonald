package com.deliciasperuanas.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="reclamo_cliente", indexes={
    @Index(name="idx_reclamo_reporta",columnList="usuario_reporta")
})
public class ReclamoCliente {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(unique=true,length=25)
    private String codigo;
    @Column(nullable=false,length=150)
    private String titulo;
    @Column(nullable=false,length=30)
    private String motivo;
    @Column(nullable=false,length=2000)
    private String descripcion;
    @Column(nullable=false,length=30)
    private String estado="Pendiente";
    @Column(name="usuario_reporta",nullable=false,length=150,updatable=false)
    private String usuarioReporta;
    @Column(nullable=false,updatable=false)
    private LocalDateTime fechaRegistro;
    @PrePersist void inicializar(){if(fechaRegistro==null)fechaRegistro=LocalDateTime.now();}
    public Long getId(){return id;}
    public String getCodigo(){return codigo;}
    public void setCodigo(String v){codigo=v;}
    public String getTitulo(){return titulo;}
    public void setTitulo(String v){titulo=v;}
    public String getMotivo(){return motivo;}
    public void setMotivo(String v){motivo=v;}
    public String getDescripcion(){return descripcion;}
    public void setDescripcion(String v){descripcion=v;}
    public String getEstado(){return estado;}
    public void setEstado(String v){estado=v;}
    public String getUsuarioReporta(){return usuarioReporta;}
    public void setUsuarioReporta(String v){usuarioReporta=v;}
    public LocalDateTime getFechaRegistro(){return fechaRegistro;}
}
