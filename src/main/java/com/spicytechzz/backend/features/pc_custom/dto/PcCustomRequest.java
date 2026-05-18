package com.spicytechzz.backend.features.pc_custom.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PcCustomRequest {
    private String ram;
    private String gpu;
    private String placaMadre;
    private String procesador;
    private String almacenamiento;
    private String gabinete;
    private String fuentePoder;

    @NotBlank private String nombre;
    @NotBlank @Email private String email;
    @NotBlank private String telefono;
    private String notasAdicionales;
}
