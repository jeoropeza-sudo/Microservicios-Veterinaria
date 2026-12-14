package com.veterinaria.ms_reserva.service;

import com.veterinaria.ms_reserva.model.Reserva;
import com.veterinaria.ms_reserva.repository.ReservaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;

    @InjectMocks
    private ReservaService reservaService;

    @Test
    void responderConfirmaLaReserva() {
        Reserva reserva = new Reserva();
        reserva.setEstado("PENDIENTE");
        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reserva));
        when(reservaRepository.save(any(Reserva.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Reserva resultado = reservaService.responder(1L, "Tu reserva quedó confirmada.");

        assertThat(resultado.getRespuesta()).isEqualTo("Tu reserva quedó confirmada.");
        assertThat(resultado.getEstado()).isEqualTo("CONFIRMADA");
        assertThat(resultado.getFechaRespuesta()).isNotNull();
        verify(reservaRepository).save(reserva);
    }
}
