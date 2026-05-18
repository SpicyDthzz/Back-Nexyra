package com.spicytechzz.backend.features.pc_custom.dto;

import com.spicytechzz.backend.features.pc_custom.model.PcCustomSolicitud;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PcCustomResponse {
    private Long id;
    private String ram;
    private String gpu;
    private String placaMadre;
    private String procesador;
    private String almacenamiento;
    private String gabinete;
    private String fuentePoder;
    private String nombre;
    private String email;
    private String telefono;
    private String notasAdicionales;
    private boolean gestionada;
    private LocalDateTime fechaSolicitud;

    public static PcCustomResponse from(PcCustomSolicitud s) {
        PcCustomResponse dto = new PcCustomResponse();
        dto.setId(s.getId());
        dto.setRam(s.getRam());
        dto.setGpu(s.getGpu());
        dto.setPlacaMadre(s.getPlacaMadre());
        dto.setProcesador(s.getProcesador());
        dto.setAlmacenamiento(s.getAlmacenamiento());
        dto.setGabinete(s.getGabinete());
        dto.setFuentePoder(s.getFuentePoder());
        dto.setNombre(s.getNombre());
        dto.setEmail(s.getEmail());
        dto.setTelefono(s.getTelefono());
        dto.setNotasAdicionales(s.getNotasAdicionales());
        dto.setGestionada(s.isGestionada());
        dto.setFechaSolicitud(s.getFechaSolicitud());
        return dto;
    }
}
