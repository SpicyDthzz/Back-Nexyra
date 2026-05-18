package com.spicytechzz.backend.features.contacto.dto;

import com.spicytechzz.backend.features.contacto.model.ContactoMensaje;
import com.spicytechzz.backend.features.contacto.model.EstadoContacto;
import com.spicytechzz.backend.features.contacto.model.TipoServicio;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SeguimientoResponse {
    private String numeroTicket;
    private String nombre;
    private TipoServicio tipoServicio;
    private EstadoContacto estado;
    private String respuesta;
    private LocalDateTime fechaCreacion;

    public static SeguimientoResponse from(ContactoMensaje m) {
        SeguimientoResponse r = new SeguimientoResponse();
        r.setNumeroTicket(String.format("TKT-%04d", m.getTicketNumero()));
        r.setNombre(m.getNombre());
        r.setTipoServicio(m.getTipoServicio());
        r.setEstado(m.getEstado());
        r.setRespuesta(m.getRespuesta());
        r.setFechaCreacion(m.getFechaCreacion());
        return r;
    }
}
