package com.spicytechzz.backend.features.equipment.dto;

import com.spicytechzz.backend.features.equipment.model.Equipo;
import com.spicytechzz.backend.features.equipment.model.Intervencion;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class EquipoResponse {
    private Long id;
    private String codigoUnico;
    private String nombreEquipo;
    private String descripcionServicio;
    private BigDecimal precioFinal;
    private String estado;
    private String tipo;
    private String marca;
    private String modelo;
    private String serie;
    private String especificaciones;
    private String observaciones;
    private String clienteNombre;
    private String clienteEmail;
    private String clienteTelefono;
    private LocalDateTime fechaRegistro;
    private List<IntervencionResponse> historial;

    public static EquipoResponse fromEquipo(Equipo e) {
        EquipoResponse dto = new EquipoResponse();
        dto.setId(e.getId());
        dto.setCodigoUnico(e.getCodigoUnico());
        dto.setNombreEquipo(e.getNombreEquipo());
        dto.setDescripcionServicio(e.getDescripcionServicio());
        dto.setPrecioFinal(e.getPrecioFinal());
        dto.setEstado(e.getEstado() != null ? e.getEstado().name() : null);
        dto.setTipo(e.getTipo());
        dto.setMarca(e.getMarca());
        dto.setModelo(e.getModelo());
        dto.setSerie(e.getSerie());
        dto.setEspecificaciones(e.getEspecificaciones());
        dto.setObservaciones(e.getObservaciones());
        dto.setFechaRegistro(e.getFechaRegistro());
        if (e.getUsuario() != null) {
            dto.setClienteNombre(e.getUsuario().getNombre());
            dto.setClienteEmail(e.getUsuario().getEmail());
            dto.setClienteTelefono(e.getUsuario().getTelefono());
        } else {
            dto.setClienteNombre(e.getClienteNombreManual());
            dto.setClienteEmail(e.getClienteEmailManual());
            dto.setClienteTelefono(e.getClienteTelefonoManual());
        }
        return dto;
    }

    public static EquipoResponse fromEquipoWithHistorial(Equipo e, List<Intervencion> intervenciones) {
        EquipoResponse dto = fromEquipo(e);
        dto.setHistorial(intervenciones.stream().map(IntervencionResponse::from).toList());
        return dto;
    }
}
