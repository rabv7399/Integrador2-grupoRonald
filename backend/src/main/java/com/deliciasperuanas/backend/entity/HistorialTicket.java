package com.deliciasperuanas.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="historial_ticket")
public class HistorialTicket {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="ticket_id",nullable=false) private Ticket ticket;
 @Column(name="fecha",nullable=false,updatable=false) private LocalDateTime fecha;
 @Column(name="estado_anterior",nullable=false,length=40) private String estadoAnterior;
 @Column(name="estado_nuevo",nullable=false,length=40) private String estadoNuevo;
 @Column(name="responsable",nullable=false,length=100) private String responsable;
 @Column(name="observacion",nullable=false,length=3000) private String observacion;
 @Column(name="actualizado_por",nullable=false,length=150) private String actualizadoPor;
 @PrePersist void marcaTiempo(){if(fecha==null) fecha=LocalDateTime.now();}
 public Long getId(){return id;}
 public Ticket getTicket(){return ticket;}
 public LocalDateTime getFecha(){return fecha;}
 public String getEstadoAnterior(){return estadoAnterior;}
 public String getEstadoNuevo(){return estadoNuevo;}
 public String getResponsable(){return responsable;}
 public String getObservacion(){return observacion;}
 public String getActualizadoPor(){return actualizadoPor;}
 public HistorialTicket(){}
 public HistorialTicket(Ticket ticket,String anterior,String nuevo,String responsable,String observacion,String usuario) {
  this.ticket=ticket;this.estadoAnterior=anterior;this.estadoNuevo=nuevo;
  this.responsable=responsable;this.observacion=observacion;this.actualizadoPor=usuario;
 }
}
