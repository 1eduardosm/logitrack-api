package services;

import dtos.EntregaDTO;
import entities.*;
import repositories.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntregaServiceTest {
    @Test
    void fallbackECorrecaoManual() {
        var repo = mock(EntregaRepository.class);
        var motoristas = mock(MotoristaRepository.class);
        var veiculos = mock(VeiculoRepository.class);
        var cep = mock(CepService.class);
        var m = new Motorista();
        m.setId(1);
        var v = new Veiculo();
        v.setId(1);
        when(motoristas.findById(1)).thenReturn(Optional.of(m));
        when(veiculos.findById(1)).thenReturn(Optional.of(v));
        when(repo.saveAndFlush(any(Entrega.class))).thenAnswer(i -> {
            Entrega e = i.getArgument(0);
            e.setId(1);
            return e;
        });
        var service = new EntregaService(repo, motoristas, veiculos, cep);
        var d = new EntregaDTO("Entrega teste", "Rua Manual, 100", "01001000", null, null, 1, 1);
        assertEquals("Rua Manual, 100", service.create(d).enderecoDestino());
        when(cep.consultarCep("01001000")).thenReturn("Praça da Sé, Sé, São Paulo, SP");
        assertEquals("Praça da Sé, Sé, São Paulo, SP", service.create(d).enderecoDestino());
        var e = new Entrega();
        e.setId(1);
        when(repo.findById(1)).thenReturn(Optional.of(e));
        var alterado = new EntregaDTO("Entrega teste", "Rua Corrigida, 200", "01001000", null, null, 1, 1);
        assertEquals("Rua Corrigida, 200", service.update(1, alterado).enderecoDestino());
        verify(cep, times(2)).consultarCep("01001000");
    }
}