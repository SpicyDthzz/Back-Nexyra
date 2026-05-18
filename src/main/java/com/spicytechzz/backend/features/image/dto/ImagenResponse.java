package com.spicytechzz.backend.features.image.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ImagenResponse {
    private String url;
    private String publicId;
}
