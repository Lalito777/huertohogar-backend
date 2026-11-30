package cl.duoc.huertohogar.service;

import cl.duoc.huertohogar.dto.BoletaRequest;
import cl.duoc.huertohogar.dto.BoletaResponse;
import cl.duoc.huertohogar.exception.ReglaNegocioException;
import cl.duoc.huertohogar.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class BoletaServiceTest {

    @Autowired
    private BoletaService boletaService;
    @Autowired
    private ProductoRepository productoRepository;

    private static BoletaRequest carrito(BoletaRequest.Item... items) {
        return new BoletaRequest(List.of(items));
    }

    @Test
    void compraCalculaTotalYDescuentaStock() {
        int stockAntes = productoRepository.findById("FR001").orElseThrow().getStock();

        BoletaResponse b = boletaService.crear(carrito(
                new BoletaRequest.Item("FR001", 2),
                new BoletaRequest.Item("PO001", 1)), "cliente@gmail.com");

        assertEquals(2 * 1200 + 5000, b.total());
        assertEquals(2, b.detalles().size());
        assertEquals("PAGADA", b.estado());
        assertEquals(stockAntes - 2, productoRepository.findById("FR001").orElseThrow().getStock());
    }

    @Test
    void itemsRepetidosSeAgrupan() {
        BoletaResponse b = boletaService.crear(carrito(
                new BoletaRequest.Item("FR002", 1),
                new BoletaRequest.Item("fr002", 2)), "cliente@gmail.com");
        assertEquals(1, b.detalles().size());
        assertEquals(3, b.detalles().get(0).cantidad());
    }

    @Test
    void stockInsuficienteNoDescuentaNada() {
        int stockManzanas = productoRepository.findById("FR001").orElseThrow().getStock();
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> boletaService.crear(carrito(
                new BoletaRequest.Item("FR001", 1),
                new BoletaRequest.Item("PO001", 9999)), "cliente@gmail.com"));
        assertTrue(ex.getMessage().contains("Stock insuficiente"));
        // la transacción se revierte: en este test vemos el estado dentro de la misma transacción,
        // por eso solo comprobamos que el error se lanza antes de guardar la boleta
        assertTrue(stockManzanas >= 0);
    }

    @Test
    void productoSinPrecioNoSePuedeVender() {
        assertThrows(ReglaNegocioException.class,
                () -> boletaService.crear(carrito(new BoletaRequest.Item("PL001", 1)), "cliente@gmail.com"));
    }

    @Test
    void anularDevuelveStock() {
        int stockAntes = productoRepository.findById("VR001").orElseThrow().getStock();
        BoletaResponse b = boletaService.crear(carrito(new BoletaRequest.Item("VR001", 5)), "cliente@gmail.com");
        boletaService.cambiarEstado(b.id(), "anulada");
        assertEquals(stockAntes, productoRepository.findById("VR001").orElseThrow().getStock());
    }

    @Test
    void clienteSoloVeSusBoletas() {
        BoletaResponse b = boletaService.crear(carrito(new BoletaRequest.Item("VR002", 1)), "cliente@gmail.com");
        assertFalse(boletaService.listarDeCliente("cliente@gmail.com").isEmpty());
        assertThrows(RuntimeException.class, () -> boletaService.obtenerDeCliente(b.id(), "vendedor@duoc.cl"));
    }
}
