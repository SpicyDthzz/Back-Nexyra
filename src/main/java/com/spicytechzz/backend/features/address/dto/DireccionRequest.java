package com.spicytechzz.backend.features.address.dto;

import lombok.Data;

@Data
public class DireccionRequest {
    private String alias;
    private String calle;
    private String ciudad;
    private String region;
    private String codigoPostal;
}
