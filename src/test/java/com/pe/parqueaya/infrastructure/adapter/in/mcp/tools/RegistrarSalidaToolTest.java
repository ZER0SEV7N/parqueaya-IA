package com.pe.parqueaya.infrastructure.adapter.in.mcp.tools;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pe.parqueaya.domain.model.Salida;
import com.pe.parqueaya.domain.port.in.RegistrarSalidaUseCase;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

class RegistrarSalidaToolTest {

    private final RegistrarSalidaUseCase registrarSalida = mock(RegistrarSalidaUseCase.class);
    private final RegistrarSalidaTool tool = new RegistrarSalidaTool(registrarSalida);

    @Test
    void ejecutaElCasoDeUsoYDevuelveLosDatosDeLaSalida() {
        var salida = new Salida("AAA-000", "MIRAFLORES", LocalDateTime.now(), LocalDateTime.now(),
                75, new BigDecimal("12.50"));
        when(registrarSalida.registrar("AAA-000")).thenReturn(salida);

        var resultado = tool.ejecutar(new ObjectMapper().createObjectNode().put("placa", "AAA-000"));

        assertThat(tool.nombre()).isEqualTo("registrar_salida");
        assertThat(tool.soloLectura()).isFalse();
        assertThat(tool.esquemaEntrada()).containsEntry("required", java.util.List.of("placa"));
        assertThat(resultado).isEqualTo(Map.of(
                "placa", "AAA-000",
                "sede", "MIRAFLORES",
                "minutos", 75L,
                "monto", new BigDecimal("12.50")));
        verify(registrarSalida).registrar("AAA-000");
    }
}
