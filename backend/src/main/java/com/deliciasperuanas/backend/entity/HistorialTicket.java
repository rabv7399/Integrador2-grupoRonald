package com.deliciasperuanas.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Registro inmutable de acciones realizadas sobre un incidente. */
@Entity
@Table(name="historial_ticket", indexes=@Index(name="idx_historial_ticket",columnList="ticket_id"))
public class HistorialTicket {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="ticket_id",nullable=false)
    private Ticket ticket;

    @Column(name="estado_anterior",length=40)
    private String estadoAnterior;
    @Column(name="estado_nuevo",nullable=false,length=40)
    private String estadoNuevo;
    @Column(name="prioridad_anterior",length=2)
    private String prioridadAnterior;
    @Column(name="prioridad_nueva",nullable=false,length=2)
    private String prioridadNueva;
    @Column(name="responsable_anterior",length=100)
    private String responsableAnterior;
    @Column(name="responsable_nuevo",length=100)
    private String responsableNuevo;
    @Column(nullable=false,length=1500)
    private String comentario;
    @Column(name="realizado_por",nullable=false,length=150)
    private String realizadoPor;
    @Column(name="fecha_cambio",nullable=false,updatable=false)
    private LocalDateTime fechaCambio;

    @PrePersist void fecha() {
        if(fechaCambio==null)fechaCambio=LocalDateTime.now(ZoneId.of("America/Lima"));
    }
    public Long getId(){return id;}
    public Ticket getTicket(){return ticket;}
    public void setTicket(Ticket x){ticket=x;}
    public String getEstadoAnterior(){return estadoAnterior;}
    public void setEstadoAnterior(String x){estadoAnterior=x;}
    public String getEstadoNuevo(){return estadoNuevo;}
    public void setEstadoNuevo(String x){estadoNuevo=x;}
    public String getPrioridadAnterior(){return prioridadAnterior;}
    public void setPrioridadAnterior(String x){prioridadAnterior=x;}
    public String getPrioridadNueva(){return prioridadNueva;}
    public void setPrioridadNueva(String x){prioridadNueva=x;}
    public String getResponsableAnterior(){return responsableAnterior;}
    public void setResponsableAnterior(String x){responsableAnterior=x;}
    public String getResponsableNuevo(){return responsableNuevo;}
    public void setResponsableNuevo(String x){responsableNuevo=x;}
    public String getComentario(){return comentario;}
    public void setComentario(String x){comentario=x;}
    public String getRealizadoPor(){return realizadoPor;}
    public void setRealizadoPor(String x){realizadoPor=x;}
    public LocalDateTime getFechaCambio(){return fechaCambio;}
}
