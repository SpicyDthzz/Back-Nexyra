package back_spicytechzz.backend.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CarritoResponse {

    private List<CarritoItemResponse> items;
    private BigDecimal total;
    private Integer totalItems;

    public CarritoResponse(List<CarritoItemResponse> items) {
        this.items = items;
        this.total = items.stream()
                .map(CarritoItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalItems = items.stream()
                .mapToInt(CarritoItemResponse::getCantidad)
                .sum();
    }
}
