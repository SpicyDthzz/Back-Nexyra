package com.spicytechzz.backend.features.contacto.dto;

import com.spicytechzz.backend.features.contacto.model.TipoServicio;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContactoRequest {
    private String nombre;
    private String email;
    private String telefono;
    private TipoServicio tipoServicio;
    private String marcaModelo;
    private String descripcion;
}
