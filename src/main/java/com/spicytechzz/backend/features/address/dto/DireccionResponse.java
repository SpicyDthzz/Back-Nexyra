package com.spicytechzz.backend.features.address.dto;

import com.spicytechzz.backend.features.address.model.Direccion;
import lombok.Data;

@Data
public class DireccionResponse {
    private Long id;
    private String alias;
    private String calle;
    private String ciudad;
    private String region;
    private String codigoPostal;
    private boolean esPrincipal;

    public static DireccionResponse from(Direccion d) {
        DireccionResponse r = new DireccionResponse();
        r.setId(d.getId());
        r.setAlias(d.getAlias());
        r.setCalle(d.getCalle());
        r.setCiudad(d.getCiudad());
        r.setRegion(d.getRegion());
        r.setCodigoPostal(d.getCodigoPostal());
        r.setEsPrincipal(d.isEsPrincipal());
        return r;
    }
}
