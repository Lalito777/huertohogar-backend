package cl.duoc.huertohogar.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Pruebas de integración de la API: login, JWT, refresh y permisos por rol. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class SeguridadApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;

    private JsonNode login(String correo, String password) throws Exception {
        String cuerpo = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + correo + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(cuerpo);
    }

    private String token(String correo, String password) throws Exception {
        return "Bearer " + login(correo, password).get("accessToken").asText();
    }

    @Test
    void catalogoEsPublico() throws Exception {
        mvc.perform(get("/api/v1/productos")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(8));
        mvc.perform(get("/api/v1/productos/FR001")).andExpect(status().isOk())
                .andExpect(jsonPath("$.categoria").value("Frutas Frescas"));
        mvc.perform(get("/api/v2/productos?pagina=0&tamano=3")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3));
    }

    @Test
    void loginEntregaTokensYUsuarioSinPassword() throws Exception {
        JsonNode r = login("admin@duoc.cl", "admin123");
        org.junit.jupiter.api.Assertions.assertFalse(r.get("accessToken").asText().isBlank());
        org.junit.jupiter.api.Assertions.assertFalse(r.get("refreshToken").asText().isBlank());
        org.junit.jupiter.api.Assertions.assertEquals("Administrador", r.get("usuario").get("tipo").asText());
        org.junit.jupiter.api.Assertions.assertNull(r.get("usuario").get("password"));
    }

    @Test
    void loginConClaveIncorrectaDa401() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@duoc.cl\",\"password\":\"mala\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sinTokenNoSePuedeCrearProducto() throws Exception {
        mvc.perform(post("/api/v1/productos").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenInvalidoDa401() throws Exception {
        mvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer token.falso.123"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void vendedorVeOrdenesPeroNoUsuariosNiEdicion() throws Exception {
        String t = token("vendedor@duoc.cl", "vend1234");
        mvc.perform(get("/api/v1/boletas").header("Authorization", t)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/usuarios").header("Authorization", t)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/productos/FR001").header("Authorization", t)).andExpect(status().isForbidden());
    }

    @Test
    void clienteCompraPeroNoVeOrdenesAjenas() throws Exception {
        String t = token("cliente@gmail.com", "cliente1");
        mvc.perform(post("/api/v1/boletas").header("Authorization", t).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"idProducto\":\"FR003\",\"cantidad\":2}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(1600));
        mvc.perform(get("/api/v1/boletas/mis-boletas").header("Authorization", t)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/boletas").header("Authorization", t)).andExpect(status().isForbidden());
    }

    @Test
    void adminHaceCrudDeProducto() throws Exception {
        String t = token("admin@duoc.cl", "admin123");
        String producto = "{\"id\":\"TS999\",\"nombre\":\"Producto Test\",\"categoria\":\"Frutas Frescas\","
                + "\"precio\":990,\"unidad\":\"kilo\",\"stock\":10,\"stockCritico\":5,\"descripcion\":\"x\",\"imagen\":\"\"}";
        mvc.perform(post("/api/v1/productos").header("Authorization", t)
                        .contentType(MediaType.APPLICATION_JSON).content(producto))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/productos").header("Authorization", t)
                        .contentType(MediaType.APPLICATION_JSON).content(producto))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/v1/productos/TS999").header("Authorization", t)
                        .contentType(MediaType.APPLICATION_JSON).content(producto.replace("990", "1990")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.precio").value(1990));
        mvc.perform(delete("/api/v1/productos/TS999").header("Authorization", t))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/productos/TS999")).andExpect(status().isNotFound());
    }

    @Test
    void refreshEntregaNuevoAccessToken() throws Exception {
        String refresh = login("cliente@gmail.com", "cliente1").get("refreshToken").asText();
        mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
        // un access token no sirve como refresh
        String access = login("cliente@gmail.com", "cliente1").get("accessToken").asText();
        mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + access + "\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("La sesión expiró o el token no es válido. Inicia sesión nuevamente."));
    }

    @Test
    void registroCreaClienteYValidaRun() throws Exception {
        String base = "{\"run\":\"%s\",\"nombre\":\"Ana\",\"apellidos\":\"Pérez\",\"correo\":\"%s\","
                + "\"password\":\"clave1\",\"region\":\"Región Metropolitana\",\"comuna\":\"Santiago\",\"direccion\":\"Calle 1\",\"tipo\":\"Administrador\"}";
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(String.format(base, "190110222", "ana@gmail.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("Cliente")); // aunque pida Administrador, queda Cliente
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(String.format(base, "123", "otra@gmail.com")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void swaggerDisponible() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }
}
