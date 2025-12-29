package com.uade.TPO.Hamburgueseria.dto;

import jakarta.validation.constraints.NotBlank;

public record CodigoRequest(@NotBlank String codigo) {}