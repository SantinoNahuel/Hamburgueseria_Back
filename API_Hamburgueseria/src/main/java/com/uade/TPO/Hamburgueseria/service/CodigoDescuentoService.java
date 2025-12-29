package com.uade.TPO.Hamburgueseria.service;

import java.security.SecureRandom;
import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.uade.TPO.Hamburgueseria.entity.CodigoDescuento;
import com.uade.TPO.Hamburgueseria.repository.CodigoDescuentoRepository;

import lombok.Data;

@Service
public class CodigoDescuentoService {
    @Autowired
    private CodigoDescuentoRepository codigoDescuentoRepository;

    public CodigoDescuentoService(CodigoDescuentoRepository codigoDescuentoRepository) {
        this.codigoDescuentoRepository = codigoDescuentoRepository;
    }

    private static final String LETRAS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int LONGITUD_CODIGO = 8;

    private String generarCodigoAleatorio() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(LONGITUD_CODIGO);
        for (int i = 0; i < LONGITUD_CODIGO; i++) {
            sb.append(LETRAS.charAt(random.nextInt(LETRAS.length())));
        }
        return sb.toString();
    }

    public String generarCodigoDescuento(int valor, int cantUsos) {
        String codigo = generarCodigoAleatorio();
        CodigoDescuento descuento = new CodigoDescuento();
        descuento.setCodigo(codigo);
        descuento.setValor(valor);
        descuento.setCantUsos(cantUsos);
        codigoDescuentoRepository.save(descuento);
        return ("Codigo Generado: " + codigo + ". Cantidad de usos: " + cantUsos);
    }

    public int cantidadUsos(String codigo) {
        return codigoDescuentoRepository.findByCodigo(codigo)
                .map(CodigoDescuento::getCantUsos)
                .orElse(0);
    }

    public int tieneUsos(String codigo) {
        return codigoDescuentoRepository.findByCodigo(codigo)
                .map(CodigoDescuento::getCantUsos)
                .orElse(0);
    }

    public java.util.List<String> listarCodigos() {
        return codigoDescuentoRepository.findAll().stream().map(CodigoDescuento::getCodigo).toList();
    }

    public int codigoValido(String codigo) {
        // Si encuentra el codigo devuelve el valor, sino devuelve 100
        return codigoDescuentoRepository.findByCodigo(codigo)
                .map(CodigoDescuento::getValor)
                .orElse(100);
    }

    @Transactional
    public void consumirCodigo(String codigo) {
        if (codigo == null || codigo.isBlank())
            return;

        // Buscamos el código (asegúrate que tu repo tenga findByCodigo)
        var descuentoOpt = codigoDescuentoRepository.findByCodigo(codigo);

        if (descuentoOpt.isPresent()) {
            var descuento = descuentoOpt.get();
            if (descuento.getCantUsos() > 0) {
                descuento.setCantUsos(descuento.getCantUsos() - 1);
                codigoDescuentoRepository.save(descuento);
            }
        }
    }

}
