package back_spicytechzz.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PagoRequest {

    @NotBlank(message = "El número de tarjeta es obligatorio")
    private String numeroTarjeta;

    @NotBlank(message = "La fecha de vencimiento es obligatoria")
    private String fechaVencimiento;

    @NotBlank(message = "El CVV es obligatorio")
    private String cvv;

    @NotBlank(message = "El nombre del titular es obligatorio")
    private String titular;
}
