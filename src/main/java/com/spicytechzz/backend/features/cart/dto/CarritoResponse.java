package com.spicytechzz.backend.features.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarritoResponse {

    private List<CarritoItemResponse> items;

    public BigDecimal getTotal() {
        if (items == null) return BigDecimal.ZERO;
        return items.stream()
            .map(CarritoItemResponse::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
