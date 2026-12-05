package com.deliciasperuanas.backend.service;

import com.deliciasperuanas.backend.dto.*;
import com.deliciasperuanas.backend.entity.*;
import com.deliciasperuanas.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

/**
 * Reclamos comerciales: pertenecen al restaurante, nunca a la mesa técnica.
 * Los roles se comprueban contra el usuario persistido, sin confiar en un menú
 * ni en la elevación de permisos de Soporte TI en el laboratorio.
 */
@Service
public class ReclamoClienteService {
    private final ReclamoClienteRepository reclamos;
    private final HistorialReclamoRepository historial;
    private final UsuarioRepository usuarios;
    public ReclamoClienteService(ReclamoClienteRepository reclamos,
            HistorialReclamoRepository historial,UsuarioRepository usuarios) {
        this.reclamos=reclamos;
        this.historial=historial;
        this.usuarios=usuarios;
    }
    private Usuario exigirUsuario(String correo){
        return usuarios.findByCorreo(correo).filter(u->Boolean.TRUE.equals(u.getActivo()))
            .orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                "Usuario no autorizado"));
    }
    private void exigirCliente(String correo){
        if(!"CLIENTE".equals(exigirUsuario(correo).getRol()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Solo clientes pueden registrar reclamos comerciales");
    }
    private void exigirRestaurante(String correo){
        String rol=exigirUsuario(correo).getRol();
        if(!"ADMIN".equals(rol) && !"SUPERVISOR".equals(rol))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Los reclamos los atiende el restaurante, no Soporte TI");
    }
    private ReclamoCliente buscar(Long id){
        return reclamos.findById(id).orElseThrow(()->
            new ResponseStatusException(HttpStatus.NOT_FOUND,"Reclamo no encontrado"));
    }
    @Transactional
    public ReclamoResponse crear(CrearReclamoRequest solicitud,String correo){
        exigirCliente(correo);
        ReclamoCliente r=new ReclamoCliente();
        r.setTitulo(solicitud.titulo().trim());
        r.setMotivo(solicitud.motivo());
        r.setDescripcion(solicitud.descripcion().trim());
        r.setUsuarioReporta(correo);
        r=reclamos.saveAndFlush(r);
        r.setCodigo(String.format("REC-%06d",r.getId()));
        r=reclamos.save(r);
        agregarHistorial(r,null,"Pendiente",
            "Reclamo registrado para atención del restaurante.",correo);
        return ReclamoResponse.from(r);
    }
    @Transactional(readOnly=true)
    public List<ReclamoResponse> mios(String correo){
        exigirCliente(correo);
        return reclamos.findByUsuarioReportaIgnoreCaseOrderByFechaRegistroDesc(correo)
            .stream().map(ReclamoResponse::from).toList();
    }
    @Transactional(readOnly=true)
    public List<ReclamoResponse> listar(String gestor){
        exigirRestaurante(gestor);
        return reclamos.findAllByOrderByFechaRegistroDesc()
            .stream().map(ReclamoResponse::from).toList();
    }
    @Transactional(readOnly=true)
    public List<HistorialReclamoResponse> historial(Long id,String correo){
        ReclamoCliente r=buscar(id);
        Usuario u=exigirUsuario(correo);
        boolean esRestaurante="ADMIN".equals(u.getRol())||"SUPERVISOR".equals(u.getRol());
        boolean propietario="CLIENTE".equals(u.getRol())&&r.getUsuarioReporta().equalsIgnoreCase(correo);
        if(!esRestaurante && !propietario)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Solo el cliente y el responsable comercial pueden ver el historial");
        return historial.findByReclamo_IdOrderByIdAsc(id).stream()
            .map(HistorialReclamoResponse::from).toList();
    }
    @Transactional
    public ReclamoResponse actualizar(Long id,ActualizarReclamoRequest solicitud,String gestor){
        exigirRestaurante(gestor);
        ReclamoCliente r=buscar(id);
        String antes=r.getEstado(),despues=solicitud.estado();
        boolean permitido=antes.equals(despues) ||
            switch(antes){
                case "Pendiente" -> "En atención".equals(despues);
                case "En atención" -> "Resuelto".equals(despues);
                case "Resuelto" -> "Cerrado".equals(despues) || "En atención".equals(despues);
                default -> false;
            };
        if(!permitido || "Cerrado".equals(antes))
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Cambio de estado comercial no permitido");
        r.setEstado(despues);
        ReclamoCliente guardado=reclamos.save(r);
        agregarHistorial(guardado,antes,despues,solicitud.comentario().trim(),gestor);
        return ReclamoResponse.from(guardado);
    }
    private void agregarHistorial(ReclamoCliente r,String anterior,String nuevo,
            String comentario,String usuario){
        HistorialReclamo h=new HistorialReclamo();
        h.setReclamo(r);
        h.setEstadoAnterior(anterior);
        h.setEstadoNuevo(nuevo);
        h.setComentario(comentario);
        h.setRealizadoPor(usuario);
        historial.save(h);
    }
}
