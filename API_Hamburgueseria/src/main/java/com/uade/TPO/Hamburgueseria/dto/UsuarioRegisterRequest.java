package com.uade.TPO.Hamburgueseria.dto;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder


public class UsuarioRegisterRequest {
    private String nombre;
    private String apellido;
    private String mail;
    private String contrasenia;
}