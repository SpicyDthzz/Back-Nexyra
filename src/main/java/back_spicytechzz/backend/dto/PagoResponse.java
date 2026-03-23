package back_spicytechzz.backend.dto;

import back_spicytechzz.backend.model.Pago;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PagoResponse {

    private Long id;
    private Long pedidoId;
    private BigDecimal monto;
    private String estado;
    private String ultimosDigitos;
    private String codigoAutorizacion;
    private String metodoPago;
    private LocalDateTime fechaPago;
    private String mensaje;

    public static PagoResponse fromPago(Pago pago, String mensaje) {
        PagoResponse dto = new PagoResponse();
        dto.setId(pago.getId());
        dto.setPedidoId(pago.getPedido().getId());
        dto.setMonto(pago.getMonto());
        dto.setEstado(pago.getEstado().name());
        dto.setUltimosDigitos(pago.getUltimosDigitos());
        dto.setCodigoAutorizacion(pago.getCodigoAutorizacion());
        dto.setMetodoPago(pago.getMetodoPago());
        dto.setFechaPago(pago.getFechaPago());
        dto.setMensaje(mensaje);
        return dto;
    }
}
