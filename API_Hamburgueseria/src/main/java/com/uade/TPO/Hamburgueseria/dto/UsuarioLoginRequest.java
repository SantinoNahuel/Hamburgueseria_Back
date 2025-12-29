package com.uade.TPO.Hamburgueseria.dto;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UsuarioLoginRequest {
    private String mail;
    private String contrasenia;
}
