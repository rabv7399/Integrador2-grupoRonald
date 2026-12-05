package com.deliciasperuanas.backend.service;

import com.deliciasperuanas.backend.dto.*;
import com.deliciasperuanas.backend.entity.*;
import com.deliciasperuanas.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Set;

@Service
public class TicketService {
    private static final Set<String> ESTADOS=Set.of("Abierto","En Diagnóstico","Resuelto","Cerrado");
    private final TicketRepository tickets;
    private final PrioridadRepository prioridades;
    private final EstadoTicketRepository estados;
    private final AsignadoARepository asignados;
    private final HistorialTicketRepository historial;
    private final UsuarioRepository usuarios;

    public TicketService(TicketRepository tickets, PrioridadRepository prioridades,
                         EstadoTicketRepository estados, AsignadoARepository asignados,
                         HistorialTicketRepository historial, UsuarioRepository usuarios){
        this.tickets=tickets;
        this.prioridades=prioridades;
        this.estados=estados;
        this.asignados=asignados;
        this.historial=historial;
        this.usuarios=usuarios;
    }

    @Transactional
    public TicketResponse crear(CrearTicketRequest request,String usuario) {
        Prioridad prioridad=prioridades.findByNivelNombre(request.prioridad())
            .orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Prioridad no registrada"));
        EstadoTicket abierto=estados.findByNombreEstado("Abierto")
            .orElseThrow(()->new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Estado inicial no configurado"));
        Ticket t=new Ticket();
        t.setTitulo(request.titulo().trim());
        t.setModuloAfectado(request.moduloAfectado().trim());
        t.setDescripcion(request.descripcion().trim());
        t.setPrioridad(prioridad);
        t.setEstado(abierto);
        t.setUsuarioReporta(usuario);
        t=tickets.saveAndFlush(t);
        t.setCodigo(String.format("INC-%06d",t.getId()));
        Ticket guardado=tickets.save(t);
        guardarHistorial(guardado,null,"Abierto",null,prioridad.getNivelNombre(),
            null,null,"Solicitud registrada y pendiente de atención.",usuario);
        return TicketResponse.from(guardado);
    }

    @Transactional(readOnly=true)
    public List<TicketResponse> listar(){
        // Los registros antiguos de cuentas CLIENTE quedan conservados pero
        // nunca aparecen en la bandeja de incidencias técnicas del personal.
        return tickets.findAllByOrderByFechaRegistroDesc().stream()
            .filter(t -> usuarios.findByCorreo(t.getUsuarioReporta())
                .filter(u -> Boolean.TRUE.equals(u.getActivo())
                    && !"CLIENTE".equals(u.getRol())).isPresent())
            .map(TicketResponse::from).toList();
    }

    @Transactional(readOnly=true)
    public List<TicketResponse> listarPropios(String correo){
        return tickets.findByUsuarioReportaIgnoreCaseOrderByFechaRegistroDesc(correo)
            .stream().map(TicketResponse::from).toList();
    }

    @Transactional(readOnly=true)
    public List<HistorialTicketResponse> historial(Long id,String correo,boolean esGestor){
        Ticket ticket=buscar(id);
        if(!esGestor && !ticket.getUsuarioReporta().equalsIgnoreCase(correo)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Solo puedes consultar el seguimiento de tus propias solicitudes");
        }
        return historial.findByTicket_IdOrderByIdAsc(id).stream()
            .map(HistorialTicketResponse::from).toList();
    }

    @Transactional(readOnly=true)
    public List<AsignadoA> responsables(){
        return asignados.findAll();
    }

    @Transactional
    public TicketResponse actualizar(Long id,ActualizarTicketRequest request,String gestor){
        Ticket ticket=buscar(id);
        String antesEstado=ticket.getEstado().getNombreEstado();
        String antesPrioridad=ticket.getPrioridad().getNivelNombre();
        String antesAsignado=ticket.getAsignadoA()==null?null:ticket.getAsignadoA().getNombreResponsable();

        String nuevoEstado=request.estado()==null?antesEstado:request.estado();
        if(!ESTADOS.contains(nuevoEstado) || !transicionPermitida(antesEstado,nuevoEstado)){
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Transición de estado no permitida: "+antesEstado+" → "+nuevoEstado);
        }
        if("Cerrado".equals(antesEstado) && "Cerrado".equals(nuevoEstado)){
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "El incidente está cerrado. Reábrelo para continuar la atención");
        }
        if(request.estado()!=null){
            EstadoTicket e=estados.findByNombreEstado(nuevoEstado)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Estado no configurado"));
            ticket.setEstado(e);
        }
        if(request.prioridad()!=null){
            Prioridad prioridad=prioridades.findByNivelNombre(request.prioridad())
                .orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Prioridad no registrada"));
            ticket.setPrioridad(prioridad);
        }
        if(request.asignadoAId()!=null){
            if(request.asignadoAId()==0L){
                ticket.setAsignadoA(null);
            } else {
                AsignadoA responsable=asignados.findById(request.asignadoAId())
                    .orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Responsable no registrado"));
                ticket.setAsignadoA(responsable);
            }
        }
        Ticket guardado=tickets.save(ticket);
        guardarHistorial(guardado,antesEstado,guardado.getEstado().getNombreEstado(),
            antesPrioridad,guardado.getPrioridad().getNivelNombre(),
            antesAsignado,
            guardado.getAsignadoA()==null?null:guardado.getAsignadoA().getNombreResponsable(),
            request.comentario().trim(),gestor);
        return TicketResponse.from(guardado);
    }

    private boolean transicionPermitida(String anterior,String siguiente){
        if(anterior.equals(siguiente))return true;
        return switch(anterior){
            case "Abierto" -> "En Diagnóstico".equals(siguiente);
            case "En Diagnóstico" -> "Abierto".equals(siguiente)||"Resuelto".equals(siguiente);
            case "Resuelto" -> "En Diagnóstico".equals(siguiente)||"Cerrado".equals(siguiente);
            case "Cerrado" -> "En Diagnóstico".equals(siguiente);
            default -> false;
        };
    }

    private Ticket buscar(Long id){
        return tickets.findById(id).orElseThrow(()->
            new ResponseStatusException(HttpStatus.NOT_FOUND,"Incidente no encontrado"));
    }

    private void guardarHistorial(Ticket ticket,String estadoAnterior,String estadoNuevo,
             String prioridadAnterior,String prioridadNueva,
             String asignadoAnterior,String asignadoNuevo,String comentario,String usuario){
        HistorialTicket registro=new HistorialTicket();
        registro.setTicket(ticket);
        registro.setEstadoAnterior(estadoAnterior);
        registro.setEstadoNuevo(estadoNuevo);
        registro.setPrioridadAnterior(prioridadAnterior);
        registro.setPrioridadNueva(prioridadNueva);
        registro.setResponsableAnterior(asignadoAnterior);
        registro.setResponsableNuevo(asignadoNuevo);
        registro.setComentario(comentario);
        registro.setRealizadoPor(usuario);
        historial.save(registro);
    }
}
