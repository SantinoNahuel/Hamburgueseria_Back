package com.uade.TPO.Hamburgueseria.service;

import com.uade.TPO.Hamburgueseria.entity.Usuario;
import java.util.Collection; // <--- NO OLVIDES IMPORTAR ESTO

public interface JwtService {
    void validate(String token) throws Exception;

    String generateToken(Usuario user);

    // --- AGREGAR ESTE MÉTODO NUEVO ---
    String generateToken(String username, Collection<String> roles);
    // ---------------------------------

    boolean isTokenValid(String token, Usuario user);

    String extractUsername(String token);

    // Agrega esto si te falta para extraer roles en el filtro
    // List<String> extractRoles(String token);
}
