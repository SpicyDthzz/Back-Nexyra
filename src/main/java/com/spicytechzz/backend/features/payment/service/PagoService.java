package com.spicytechzz.backend.features.payment.service;

import com.spicytechzz.backend.features.payment.dto.PagoRequest;
import com.spicytechzz.backend.features.payment.dto.PagoResponse;
import com.spicytechzz.backend.features.payment.model.Pago;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PagoService {

    private static final String TARJETA_RECHAZADA = "4000000000000002";

    public PagoResponse procesarPago(PagoRequest request) {
        String numeroLimpio = request.getNumeroTarjeta().replaceAll("\\s+", "");
        String ultimosDigitos = numeroLimpio.substring(Math.max(0, numeroLimpio.length() - 4));

        Pago pago = new Pago();
        pago.setUltimosDigitos(ultimosDigitos);
        pago.setMonto(BigDecimal.ZERO);

        if (numeroLimpio.equals(TARJETA_RECHAZADA)) {
            pago.setEstado(Pago.EstadoPago.RECHAZADO);
            return PagoResponse.fromPago(pago, "Pago rechazado por el banco.");
        }

        pago.setEstado(Pago.EstadoPago.APROBADO);
        pago.setCodigoAutorizacion(UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        return PagoResponse.fromPago(pago, "Simulación de pago exitosa.");
    }
}
