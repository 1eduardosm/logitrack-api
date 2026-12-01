package services;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MotoristaServiceTest {
    @Test
    void cpfValido() {
        assertTrue(MotoristaService.validarCPF("52998224725"));
    }

    @Test
    void cpfInvalido() {
        assertFalse(MotoristaService.validarCPF("12345678901"));
        assertFalse(MotoristaService.validarCPF("11111111111"));
    }
}