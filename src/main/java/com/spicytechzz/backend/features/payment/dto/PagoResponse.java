package com.spicytechzz.backend.features.payment.dto;

import com.spicytechzz.backend.features.payment.model.Pago;
import lombok.Data;

@Data
public class PagoResponse {

    private String estado;
    private String ultimosDigitos;
    private String codigoAutorizacion;
    private String mensaje;

    public static PagoResponse fromPago(Pago pago, String mensaje) {
        PagoResponse dto = new PagoResponse();
        dto.setEstado(pago.getEstado().name());
        dto.setUltimosDigitos(pago.getUltimosDigitos());
        dto.setCodigoAutorizacion(pago.getCodigoAutorizacion());
        dto.setMensaje(mensaje);
        return dto;
    }
}
