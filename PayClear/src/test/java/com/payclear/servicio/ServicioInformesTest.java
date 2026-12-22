package com.payclear.servicio;

import com.payclear.modelo.Expense;
import com.payclear.informes.ResumenCategoriaDTO;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.AccessDeniedException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Equipo PayClear
 */
class ServicioInformesTest {

    private final ServicioInformes servicio = new ServicioInformes();

    private Expense crearGasto(String concepto, double importe, String categoria, String pagador, boolean saldado) {
        return new Expense("1", concepto, importe, pagador, "2026-12-16", categoria, saldado);
    }
    
    @Test
    void construyeParametrosFiltroNormalizandoNulosYEspacios() {
        Map<String, Object> params = servicio.construirParametrosFiltro(null, "   ", "todos", "");

        assertEquals(ServicioInformes.VALOR_TODOS, params.get(ServicioInformes.PARAM_PARTICIPANTE));
        assertEquals(ServicioInformes.VALOR_TODOS, params.get(ServicioInformes.PARAM_CATEGORIA));
        assertEquals(ServicioInformes.VALOR_TODOS, params.get(ServicioInformes.PARAM_ESTADO));
        assertEquals(ServicioInformes.VALOR_TODOS_GRUPOS, params.get(ServicioInformes.PARAM_NOMBRE_GRUPO));
    }

    @Test
    void filtraGastosPorParticipanteCategoriaYEstado() {
        List<Expense> gastos = List.of(
                crearGasto("Súper", 15.00, "Comida", "Luis", false),
                crearGasto("Cena", 40.00, "Comida", "Ana", false),
                crearGasto("Gasolina", 25.00, "Transporte", "Luis", true)
        );

        assertEquals(3, servicio.filtrarGastos(gastos, null, "Todos", "").size());
        assertEquals(2, servicio.filtrarGastos(gastos, "luis", "Todos", "Todos").size());
        assertEquals(2, servicio.filtrarGastos(gastos, "Todos", "Comida", "Todos").size());
        assertEquals(1, servicio.filtrarGastos(gastos, "Todos", "Todos", "Saldado").size());
        assertEquals(1, servicio.filtrarGastos(gastos, "Luis", "Comida", "Pendiente").size());
        assertTrue(servicio.filtrarGastos(gastos, "Pablo", "Ocio", "Saldado").isEmpty());
        assertTrue(servicio.filtrarGastos(null, "Luis", "Comida", "Pendiente").isEmpty());
    }

    @Test
    void agrupaYSumaPorCategoriaOrdenadoDeMayorAMenor() {
        List<Expense> gastos = List.of(
                crearGasto("Súper", 10.50, "Comida", "Luis", false),
                crearGasto("Cena", 20.00, "Comida", "Ana", true),
                crearGasto("Metro", 5.25, "Transporte", "Luis", false)
        );

        List<ResumenCategoriaDTO> resumen = servicio.agruparPorCategoria(gastos);

        assertEquals(2, resumen.size());
        assertEquals("Comida", resumen.get(0).getCategoria());
        assertEquals(new BigDecimal("30.50"), resumen.get(0).getTotalImporte());
        assertEquals("Transporte", resumen.get(1).getCategoria());
        assertEquals(new BigDecimal("5.25"), resumen.get(1).getTotalImporte());
    }

    @Test
    void agrupaRespetandoFiltrosPreviosYNormalizaCategoriaVacia() {
        List<Expense> gastos = List.of(
                crearGasto("Varios", 12.00, null, "Luis", false),
                crearGasto("Otros", 3.50, "   ", "Luis", false),
                crearGasto("Hotel", 80.00, "Alojamiento", "Ana", true)
        );

        List<Expense> filtrados = servicio.filtrarGastos(gastos, "Luis", "Todos", "Pendiente");
        List<ResumenCategoriaDTO> resumen = servicio.agruparPorCategoria(filtrados);

        assertEquals(1, resumen.size());
        assertEquals(ServicioInformes.CATEGORIA_GENERAL, resumen.get(0).getCategoria());
        assertEquals(new BigDecimal("15.50"), resumen.get(0).getTotalImporte());
    }

    @Test
    void controlaListaVaciaYNulaEnParametrosGrafico() {
        assertTrue(servicio.agruparPorCategoria(Collections.emptyList()).isEmpty());
        assertTrue(servicio.agruparPorCategoria(null).isEmpty());

        Map<String, Object> paramsVacio = new HashMap<>();
        servicio.cargarParametrosGrafico(paramsVacio, Collections.emptyList());

        assertInstanceOf(JRBeanCollectionDataSource.class, paramsVacio.get(ServicioInformes.PARAM_DS_GRAFICO_CATEGORIAS));
        assertEquals(Boolean.FALSE, paramsVacio.get(ServicioInformes.PARAM_TIENE_DATOS_GRAFICO));

        Map<String, Object> paramsConDatos = new HashMap<>();
        servicio.cargarParametrosGrafico(paramsConDatos, List.of(crearGasto("Pan", 2.00, "Comida", "Luis", false)));

        assertInstanceOf(JRBeanCollectionDataSource.class, paramsConDatos.get(ServicioInformes.PARAM_DS_GRAFICO_CATEGORIAS));
        assertEquals(Boolean.TRUE, paramsConDatos.get(ServicioInformes.PARAM_TIENE_DATOS_GRAFICO));
    }

    @Test
    void devuelveMensajeLimpioCuandoFileNotFoundEstaEnvuelta() {
        Throwable envuelta = new RuntimeException(new JRException(new FileNotFoundException("solo_lectura.pdf")));
        String mensaje = servicio.obtenerMensajeControlado(envuelta);

        assertTrue(mensaje.contains("No se pudo guardar el archivo PDF"));
        assertFalse(mensaje.contains("Error inesperado"));
    }

    @Test
    void devuelveMensajesControladosSegunTipoDeError() {
        String msgPermisos = servicio.obtenerMensajeControlado(new AccessDeniedException("bloqueado.pdf"));
        String msgIo = servicio.obtenerMensajeControlado(new IOException("disco lleno"));
        String msgJr = servicio.obtenerMensajeControlado(new JRException("plantilla inválida"));

        assertTrue(msgPermisos.contains("permisos de escritura"));
        assertTrue(msgIo.contains("Error de entrada/salida"));
        assertTrue(msgJr.contains("Error al procesar el informe JasperReports"));
    }
}