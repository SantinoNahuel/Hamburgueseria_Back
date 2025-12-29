package com.uade.TPO.Hamburgueseria.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class DescuentoDTO {
    private Long id;
    private String codigo;
    private int cantUsos;
    private int valor;
    private Boolean activo;
}
