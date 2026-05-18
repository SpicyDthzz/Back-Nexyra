package com.spicytechzz.backend.features.payment.dto;

import lombok.Data;

@Data
public class PagoRequest {
    private String numeroTarjeta;
    private String titular;
    private String vencimiento;
    private String cvv;
}
