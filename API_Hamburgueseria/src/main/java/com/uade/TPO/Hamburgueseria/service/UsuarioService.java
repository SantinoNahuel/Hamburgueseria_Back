// src/main/java/com/uade/TPO/Hamburgueseria/service/UsuarioService.java
package com.uade.TPO.Hamburgueseria.service;

import com.uade.TPO.Hamburgueseria.dto.UsuarioDTO;
import com.uade.TPO.Hamburgueseria.dto.UsuarioRegisterRequest;
import com.uade.TPO.Hamburgueseria.dto.UsuarioUpdateRequest;
import com.uade.TPO.Hamburgueseria.entity.Usuario;
import com.uade.TPO.Hamburgueseria.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarios;

    public UsuarioService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    // ---- Mappers
    private UsuarioDTO toDTO(Usuario u) {
        return UsuarioDTO.builder()
                .id(u.getId())
                .nombre(u.getNombre())
                .apellido(u.getApellido())
                .mail(u.getMail())
                .build();
    }

    // ---- CRUD
    public UsuarioDTO create(UsuarioRegisterRequest req) {
        if (usuarios.existsByMail(req.getMail()))
            throw new IllegalArgumentException("Ya existe un usuario con mail: " + req.getMail());

        Usuario u = Usuario.builder()
                .nombre(req.getNombre())
                .apellido(req.getApellido())
                .mail(req.getMail())
                .contrasenia(req.getContrasenia())
                .build();

        return toDTO(usuarios.save(u));
    }

    @Transactional(readOnly = true)
    public UsuarioDTO getById(Long id) {
        Usuario u = usuarios.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));
        return toDTO(u);
    }

    @Transactional
    public void delete(Long id) {
        if (!usuarios.existsById(id))
            throw new IllegalArgumentException("Usuario no encontrado: " + id);
        usuarios.deleteById(id);
    }

    @Transactional
    public void deleteByMail(String mail) {
        usuarios.findByMail(mail).ifPresent(usuarios::delete);
    }

    @Transactional(readOnly = true)
    public List<UsuarioDTO> list() {
        return usuarios.findAll().stream().map(this::toDTO).toList();
    }

    public UsuarioDTO update(Long id, UsuarioUpdateRequest req) {
        Usuario u = usuarios.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));

        if (req.getNombre() != null)
            u.setNombre(req.getNombre());
        if (req.getApellido() != null)
            u.setApellido(req.getApellido());
        if (req.getMail() != null) {
            if (!req.getMail().equals(u.getMail()) && usuarios.existsByMail(req.getMail()))
                throw new IllegalArgumentException("Ya existe un usuario con mail: " + req.getMail());
            u.setMail(req.getMail());
        }
        if (req.getContrasenia() != null)
            u.setContrasenia(req.getContrasenia());

        return toDTO(usuarios.save(u));
    }

    // ---- Helper para otras capas (p.ej. CartService)
    @Transactional(readOnly = true)
    public Usuario requireEntity(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public Usuario requireEntityByMail(String mail) {
        return usuarios.findByMail(mail)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + mail));
    }
}
