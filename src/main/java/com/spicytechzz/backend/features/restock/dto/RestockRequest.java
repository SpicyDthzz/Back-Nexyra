package com.spicytechzz.backend.features.restock.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RestockRequest {
    private Long productoId;
    private String email;
}
