package com.spicytechzz.backend.features.contacto.dto;

import com.spicytechzz.backend.features.contacto.model.ContactoMensaje;
import com.spicytechzz.backend.features.contacto.model.EstadoContacto;
import com.spicytechzz.backend.features.contacto.model.TipoServicio;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ContactoResponse {
    private Long id;
    private String numeroTicket;
    private String nombre;
    private String email;
    private String telefono;
    private TipoServicio tipoServicio;
    private String marcaModelo;
    private String descripcion;
    private EstadoContacto estado;
    private String respuesta;
    private LocalDateTime fechaCreacion;

    public static ContactoResponse from(ContactoMensaje m) {
        ContactoResponse r = new ContactoResponse();
        r.setId(m.getId());
        r.setNumeroTicket(String.format("TKT-%04d", m.getTicketNumero()));
        r.setNombre(m.getNombre());
        r.setEmail(m.getEmail());
        r.setTelefono(m.getTelefono());
        r.setTipoServicio(m.getTipoServicio());
        r.setMarcaModelo(m.getMarcaModelo());
        r.setDescripcion(m.getDescripcion());
        r.setEstado(m.getEstado());
        r.setRespuesta(m.getRespuesta());
        r.setFechaCreacion(m.getFechaCreacion());
        return r;
    }
}
