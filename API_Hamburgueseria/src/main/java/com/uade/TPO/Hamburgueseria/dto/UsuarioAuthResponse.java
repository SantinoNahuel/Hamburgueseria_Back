package com.uade.TPO.Hamburgueseria.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UsuarioAuthResponse {
    private String accessToken;
    private String nombre;
    private String mail;
    private String role;
}
