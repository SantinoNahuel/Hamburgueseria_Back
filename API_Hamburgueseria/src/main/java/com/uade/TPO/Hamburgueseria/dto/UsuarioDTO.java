package com.uade.TPO.Hamburgueseria.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioDTO {
    public Long id;
    public String nombre;
    public String apellido;
    public String mail; // En un caso real, NUNCA devolverías el password en un DTO
}
