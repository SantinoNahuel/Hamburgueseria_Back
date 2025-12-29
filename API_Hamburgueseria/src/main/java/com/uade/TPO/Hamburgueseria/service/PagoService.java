package com.uade.TPO.Hamburgueseria.service;
import com.uade.TPO.Hamburgueseria.entity.Pago;
import com.uade.TPO.Hamburgueseria.repository.PagoRepository;
import org.springframework.stereotype.Service;

@Service
public class PagoService {
    private final PagoRepository pagoRepository;
    public PagoService(PagoRepository pagoRepository) {
        this.pagoRepository = pagoRepository;
    }

    public boolean realizarPago(Pago pago) {
        pagoRepository.save(pago);
        return true;
    }


    
}
