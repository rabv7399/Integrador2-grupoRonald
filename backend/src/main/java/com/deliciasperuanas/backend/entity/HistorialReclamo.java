package com.deliciasperuanas.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="historial_reclamo",indexes=@Index(name="idx_hist_reclamo",columnList="reclamo_id"))
public class HistorialReclamo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="reclamo_id",nullable=false)
    private ReclamoCliente reclamo;
    @Column(length=30) private String estadoAnterior;
    @Column(nullable=false,length=30) private String estadoNuevo;
    @Column(nullable=false,length=1500) private String comentario;
    @Column(nullable=false,length=150) private String realizadoPor;
    @Column(nullable=false,updatable=false) private LocalDateTime fechaCambio;
    @PrePersist void asignarFecha(){if(fechaCambio==null)fechaCambio=LocalDateTime.now();}
    public Long getId(){return id;}
    public ReclamoCliente getReclamo(){return reclamo;}
    public void setReclamo(ReclamoCliente v){reclamo=v;}
    public String getEstadoAnterior(){return estadoAnterior;}
    public void setEstadoAnterior(String v){estadoAnterior=v;}
    public String getEstadoNuevo(){return estadoNuevo;}
    public void setEstadoNuevo(String v){estadoNuevo=v;}
    public String getComentario(){return comentario;}
    public void setComentario(String v){comentario=v;}
    public String getRealizadoPor(){return realizadoPor;}
    public void setRealizadoPor(String v){realizadoPor=v;}
    public LocalDateTime getFechaCambio(){return fechaCambio;}
}
