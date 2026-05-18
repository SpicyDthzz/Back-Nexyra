package com.spicytechzz.backend.features.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResenaRequest {

    @NotNull
    private Long productoId;

    @Min(1) @Max(5)
    private int calificacion;

    @NotBlank
    private String comentario;
}
