package cl.duoc.huertohogar.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidadorUsuarioTest {

    @Test
    void runValidoConDigitoVerificador() {
        assertTrue(ValidadorUsuario.runEsValido("111111111"));
        assertTrue(ValidadorUsuario.runEsValido("19.011.022-2"));
    }

    @Test
    void runInvalido() {
        assertFalse(ValidadorUsuario.runEsValido("111111112"));
        assertFalse(ValidadorUsuario.runEsValido("abc"));
        assertFalse(ValidadorUsuario.runEsValido(null));
    }

    @Test
    void correoSoloDominiosPermitidos() {
        assertTrue(ValidadorUsuario.correoEsValido("ana@duoc.cl"));
        assertTrue(ValidadorUsuario.correoEsValido("profe@profesor.duoc.cl"));
        assertTrue(ValidadorUsuario.correoEsValido("cliente@gmail.com"));
        assertFalse(ValidadorUsuario.correoEsValido("otro@hotmail.com"));
        assertFalse(ValidadorUsuario.correoEsValido("@gmail.com"));
    }

    @Test
    void largoDePassword() {
        assertTrue(ValidadorUsuario.passwordEsValida("1234"));
        assertFalse(ValidadorUsuario.passwordEsValida("123"));
        assertFalse(ValidadorUsuario.passwordEsValida("12345678901"));
    }
}
