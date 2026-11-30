package cl.duoc.huertohogar.service;

import java.util.List;

/** Reglas de validación del cliente (mismas que el frontend, repetidas en el servidor por seguridad). */
public final class ValidadorUsuario {

    public static final List<String> DOMINIOS_VALIDOS = List.of("@duoc.cl", "@profesor.duoc.cl", "@gmail.com");

    private ValidadorUsuario() {
    }

    public static String limpiarRun(String run) {
        return run == null ? "" : run.replace(".", "").replace("-", "").trim().toUpperCase();
    }

    /** Valida RUN chileno con dígito verificador (módulo 11). */
    public static boolean runEsValido(String run) {
        String limpio = limpiarRun(run);
        if (limpio.length() < 7 || limpio.length() > 9) return false;
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);
        if (!cuerpo.matches("\\d+")) return false;
        int suma = 0;
        int multiplo = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplo;
            multiplo = multiplo < 7 ? multiplo + 1 : 2;
        }
        int resto = 11 - (suma % 11);
        char esperado = resto == 11 ? '0' : resto == 10 ? 'K' : Character.forDigit(resto, 10);
        return dv == esperado;
    }

    public static boolean correoEsValido(String correo) {
        if (correo == null) return false;
        String c = correo.trim().toLowerCase();
        int arroba = c.indexOf('@');
        return !c.isEmpty() && c.length() <= 100 && arroba > 0 && c.indexOf('.', arroba) != -1
                && DOMINIOS_VALIDOS.stream().anyMatch(c::endsWith);
    }

    public static boolean passwordEsValida(String password) {
        return password != null && password.length() >= 4 && password.length() <= 10;
    }
}
