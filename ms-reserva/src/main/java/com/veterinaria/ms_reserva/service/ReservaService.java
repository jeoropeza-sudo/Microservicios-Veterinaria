package com.veterinaria.ms_reserva.service;

import com.veterinaria.ms_reserva.model.Reserva;
import com.veterinaria.ms_reserva.repository.ReservaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    public List<Reserva> listarTodas() {
        return reservaRepository.findAll();
    }

    public Optional<Reserva> obtenerPorId(Long id) {
        return reservaRepository.findById(id);
    }

    public List<Reserva> listarPorEmail(String email) {
        return reservaRepository.findByEmailCliente(email);
    }

    public Reserva crearReserva(Reserva reserva) {
        if (reserva.getEstado() == null || reserva.getEstado().isEmpty()) {
            reserva.setEstado("PENDIENTE");
        }
        return reservaRepository.save(reserva);
    }

    public Reserva actualizarReserva(Long id, Reserva detalles, String emailAutenticado, boolean administrador) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!administrador && !reserva.getEmailCliente().equalsIgnoreCase(emailAutenticado)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        reserva.setNombreCliente(detalles.getNombreCliente());
        if (administrador && detalles.getEmailCliente() != null) {
            reserva.setEmailCliente(detalles.getEmailCliente());
        }
        reserva.setNombreMascota(detalles.getNombreMascota());
        reserva.setServicio(detalles.getServicio());
        reserva.setFecha(detalles.getFecha());
        reserva.setHora(detalles.getHora());
        if (administrador && detalles.getEstado() != null) {
            reserva.setEstado(detalles.getEstado());
        }
        return reservaRepository.save(reserva);
    }

    public Reserva cambiarEstado(Long id, String nuevoEstado) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        reserva.setEstado(nuevoEstado.toUpperCase());
        return reservaRepository.save(reserva);
    }

    public Reserva responder(Long id, String respuesta) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        reserva.setRespuesta(respuesta);
        reserva.setFechaRespuesta(LocalDateTime.now().toString());
        reserva.setEstado("CONFIRMADA");
        return reservaRepository.save(reserva);
    }

    public void eliminarReserva(Long id) {
        reservaRepository.deleteById(id);
    }
}