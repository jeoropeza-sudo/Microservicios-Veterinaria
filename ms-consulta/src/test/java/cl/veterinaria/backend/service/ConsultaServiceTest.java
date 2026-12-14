package cl.veterinaria.backend.service;

import cl.veterinaria.backend.model.Consulta;
import cl.veterinaria.backend.repository.ConsultaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultaServiceTest {

    @Mock
    private ConsultaRepository consultaRepository;

    @InjectMocks
    private ConsultaService consultaService;

    @Test
    void responderGuardaRespuestaYMarcaConsultaComoRespondida() {
        Consulta consulta = new Consulta();
        when(consultaRepository.findById(1L)).thenReturn(Optional.of(consulta));
        when(consultaRepository.save(any(Consulta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Consulta> resultado = consultaService.responder(1L, "Gracias por escribirnos.");

        assertThat(resultado).isPresent();
        assertThat(resultado.orElseThrow().getRespuesta()).isEqualTo("Gracias por escribirnos.");
        assertThat(resultado.orElseThrow().getRespondida()).isTrue();
        assertThat(resultado.orElseThrow().getFechaRespuesta()).isNotNull();
        verify(consultaRepository).save(consulta);
    }

    @Test
    void listarPorCorreoFiltraConsultasDelUsuario() {
        Consulta consulta = new Consulta();
        consulta.setCorreo("cliente@example.com");
        when(consultaRepository.findByCorreoIgnoreCaseOrderByFechaCreacionDesc("cliente@example.com"))
                .thenReturn(List.of(consulta));

        List<Consulta> resultado = consultaService.listarPorCorreo("cliente@example.com");

        assertThat(resultado).containsExactly(consulta);
        verify(consultaRepository).findByCorreoIgnoreCaseOrderByFechaCreacionDesc("cliente@example.com");
    }
}
