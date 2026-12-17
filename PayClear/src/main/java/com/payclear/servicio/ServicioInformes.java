package com.payclear.servicio;

import com.payclear.informes.ResumenCategoriaDTO;
import com.payclear.modelo.Expense;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.data.JsonDataSource;
import net.sf.jasperreports.engine.util.JRLoader;

/**
 *
 * @author Equipo PayClear
 */

public class ServicioInformes {
    public static final String PARAM_PARTICIPANTE = "P_PARTICIPANTE";
    public static final String PARAM_CATEGORIA = "P_CATEGORIA";
    public static final String PARAM_ESTADO = "P_ESTADO";
    public static final String PARAM_NOMBRE_GRUPO = "P_NOMBRE_GRUPO";
    public static final String PARAM_DS_GRAFICO_CATEGORIAS = "P_DS_GRAFICO_CATEGORIAS";
    public static final String PARAM_TIENE_DATOS_GRAFICO = "P_TIENE_DATOS_GRAFICO";
    public static final String VALOR_TODOS = "Todos";
    public static final String VALOR_TODOS_GRUPOS = "Todos los grupos";
    public static final String CATEGORIA_GENERAL = "GENERAL";
    
    public Map<String, Object> construirParametrosFiltro(
            String participante,
            String categoria,
            String estado,
            String nombreGrupo) {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put(PARAM_PARTICIPANTE, normalizarFiltro(participante));
        parametros.put(PARAM_CATEGORIA, normalizarFiltro(categoria));
        parametros.put(PARAM_ESTADO, normalizarFiltro(estado));
        parametros.put(PARAM_NOMBRE_GRUPO, normalizarNombreGrupo(nombreGrupo));
        return parametros;
    }

    public List<Expense> filtrarGastos(
            List<Expense> gastos,
            String participante,
            String categoria,
            String estado) {
        if (gastos == null || gastos.isEmpty()) {
            return Collections.emptyList();
        }
        String filtroParticipante = normalizarFiltro(participante);
        String filtroCategoria = normalizarFiltro(categoria);
        String filtroEstado = normalizarFiltro(estado);

        List<Expense> filtrados = new ArrayList<>();
        for (Expense gasto : gastos) {
            if (gasto == null) {
                continue;
            }
            if (!coincideTexto(gasto.getPayerName(), filtroParticipante)) {
                continue;
            }
            if (!coincideTexto(gasto.getCategory(), filtroCategoria)) {
                continue;
            }
            if (!coincideEstado(gasto.isSettled(), filtroEstado)) {
                continue;
            }
            filtrados.add(gasto);
        }
        return filtrados;
    }

    public List<ResumenCategoriaDTO> agruparPorCategoria(List<Expense> gastosFiltrados) {
        if (gastosFiltrados == null || gastosFiltrados.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, BigDecimal> acumulado = new LinkedHashMap<>();
        for (Expense gasto : gastosFiltrados) {
            if (gasto == null) {
                continue;
            }
            String categoria = normalizarCategoria(gasto.getCategory());
            BigDecimal importe = aBigDecimal(gasto.getAmount());
            acumulado.merge(categoria, importe, BigDecimal::add);
        }

        List<ResumenCategoriaDTO> resumen = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entrada : acumulado.entrySet()) {
            resumen.add(new ResumenCategoriaDTO(entrada.getKey(), entrada.getValue()));
        }

        resumen.sort(Comparator.comparing(ResumenCategoriaDTO::getTotalImporte).reversed());
        return resumen;
    }

    public void cargarParametrosGrafico(Map<String, Object> parametros, List<Expense> gastosFiltrados) {
        if (parametros == null) {
            return;
        }
        List<ResumenCategoriaDTO> resumen = agruparPorCategoria(gastosFiltrados);
        parametros.put(PARAM_DS_GRAFICO_CATEGORIAS, new JRBeanCollectionDataSource(resumen));
        parametros.put(PARAM_TIENE_DATOS_GRAFICO, !resumen.isEmpty());
    }

    public JasperPrint generarInformeFiltrado(
            String rutaJasper,
            List<Expense> gastos,
            String participante,
            String categoria,
            String estado,
            String nombreGrupo) throws JRException, IOException {
        List<Expense> filtrados = filtrarGastos(gastos, participante, categoria, estado);
        Map<String, Object> parametros = construirParametrosFiltro(participante, categoria, estado, nombreGrupo);
        cargarParametrosGrafico(parametros, filtrados);
        return generarDesdeJasper(rutaJasper, parametros, filtrados);
    }

    public void generarInformeFiltradoAsync(
            String rutaJasper,
            List<Expense> gastos,
            String participante,
            String categoria,
            String estado,
            String nombreGrupo,
            Consumer<JasperPrint> onExito,
            Consumer<String> onError) {
        EjecutorAsincrono.ejecutar(
                () -> generarInformeFiltrado(rutaJasper, gastos, participante, categoria, estado, nombreGrupo),
                onExito,
                causa -> {
                    if (onError != null) {
                        onError.accept(obtenerMensajeControlado(causa));
                    }
                }
        );
    }

    public JasperPrint generarDesdeJsonRecurso(
            String rutaJasper,
            String rutaJsonRecurso,
            String expresionSeleccion,
            Map<String, Object> parametros) throws JRException, IOException {
        try (InputStream flujoJasper = getClass().getResourceAsStream(rutaJasper);
             InputStream flujoJson = getClass().getResourceAsStream(rutaJsonRecurso)) {
            if (flujoJasper == null) {
                throw new IOException("No se encontró el archivo compilado en recursos: " + rutaJasper);
            }
            if (flujoJson == null) {
                throw new IOException("No se encontró el archivo JSON en recursos: " + rutaJsonRecurso);
            }
            JasperReport reporte = (JasperReport) JRLoader.loadObject(flujoJasper);
            JsonDataSource dataSource = crearJsonDataSource(flujoJson, expresionSeleccion);
            return rellenarConDataSource(reporte, parametros, dataSource);
        }
    }

    public JasperPrint generarDesdeArchivoJson(
            String rutaJasper,
            Path archivoJson,
            String expresionSeleccion,
            Map<String, Object> parametros) throws JRException, IOException {
        if (archivoJson == null || !Files.exists(archivoJson)) {
            throw new IOException("No existe el archivo JSON de origen seleccionado.");
        }
        try (InputStream flujoJasper = getClass().getResourceAsStream(rutaJasper);
             InputStream flujoJson = Files.newInputStream(archivoJson)) {
            if (flujoJasper == null) {
                throw new IOException("No se encontró el archivo compilado en recursos: " + rutaJasper);
            }
            JasperReport reporte = (JasperReport) JRLoader.loadObject(flujoJasper);
            JsonDataSource dataSource = crearJsonDataSource(flujoJson, expresionSeleccion);
            return rellenarConDataSource(reporte, parametros, dataSource);
        }
    }

    public void generarDesdeJsonRecursoAsync(
            String rutaJasper,
            String rutaJsonRecurso,
            String expresionSeleccion,
            Map<String, Object> parametros,
            Consumer<JasperPrint> onExito,
            Consumer<String> onError) {
        EjecutorAsincrono.ejecutar(
                () -> generarDesdeJsonRecurso(rutaJasper, rutaJsonRecurso, expresionSeleccion, parametros),
                onExito,
                causa -> {
                    if (onError != null) {
                        onError.accept(obtenerMensajeControlado(causa));
                    }
                }
        );
    }

    public void generarDesdeArchivoJsonAsync(
            String rutaJasper,
            Path archivoJson,
            String expresionSeleccion,
            Map<String, Object> parametros,
            Consumer<JasperPrint> onExito,
            Consumer<String> onError) {
        EjecutorAsincrono.ejecutar(
                () -> generarDesdeArchivoJson(rutaJasper, archivoJson, expresionSeleccion, parametros),
                onExito,
                causa -> {
                    if (onError != null) {
                        onError.accept(obtenerMensajeControlado(causa));
                    }
                }
        );
    }

    public JasperPrint generarDesdeJasper(String rutaRecurso, Map<String, Object> parametros, List<?> datos)
            throws JRException, IOException {
        try (InputStream flujo = getClass().getResourceAsStream(rutaRecurso)) {
            if (flujo == null) {
                throw new IOException("No se encontró el archivo compilado en recursos: " + rutaRecurso);
            }
            JasperReport reporte = (JasperReport) JRLoader.loadObject(flujo);
            return rellenarReporte(reporte, parametros, datos);
        }
    }

    public JasperPrint generarDesdeJrxml(String rutaRecurso, Map<String, Object> parametros, List<?> datos)
            throws JRException, IOException {
        try (InputStream flujo = getClass().getResourceAsStream(rutaRecurso)) {
            if (flujo == null) {
                throw new IOException("No se encontró la plantilla JRXML en recursos: " + rutaRecurso);
            }
            JasperReport reporte = JasperCompileManager.compileReport(flujo);
            return rellenarReporte(reporte, parametros, datos);
        }
    }

    private JasperPrint rellenarReporte(JasperReport reporte, Map<String, Object> parametros, List<?> datos)
            throws JRException {
        List<?> listaSegura = (datos != null) ? datos : Collections.emptyList();
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(listaSegura);
        return rellenarConDataSource(reporte, parametros, dataSource);
    }

    private JasperPrint rellenarConDataSource(
            JasperReport reporte,
            Map<String, Object> parametros,
            JRDataSource dataSource) throws JRException {
        Map<String, Object> paramsSeguros = (parametros != null) ? new HashMap<>(parametros) : new HashMap<>();
        paramsSeguros.putIfAbsent(PARAM_PARTICIPANTE, VALOR_TODOS);
        paramsSeguros.putIfAbsent(PARAM_CATEGORIA, VALOR_TODOS);
        paramsSeguros.putIfAbsent(PARAM_ESTADO, VALOR_TODOS);
        paramsSeguros.putIfAbsent(PARAM_NOMBRE_GRUPO, VALOR_TODOS_GRUPOS);
        paramsSeguros.putIfAbsent(PARAM_DS_GRAFICO_CATEGORIAS, new JRBeanCollectionDataSource(Collections.emptyList()));
        paramsSeguros.putIfAbsent(PARAM_TIENE_DATOS_GRAFICO, Boolean.FALSE);
        return JasperFillManager.fillReport(reporte, paramsSeguros, dataSource);
    }

    private JsonDataSource crearJsonDataSource(InputStream flujoJson, String expresionSeleccion) throws JRException {
        if (expresionSeleccion == null || expresionSeleccion.isBlank()) {
            return new JsonDataSource(flujoJson);
        }
        return new JsonDataSource(flujoJson, expresionSeleccion.trim());
    }

    private String normalizarFiltro(String valor) {
        if (valor == null || valor.isBlank() || VALOR_TODOS.equalsIgnoreCase(valor.trim())) {
            return VALOR_TODOS;
        }
        return valor.trim();
    }

    private String normalizarNombreGrupo(String nombreGrupo) {
        if (nombreGrupo == null || nombreGrupo.isBlank()) {
            return VALOR_TODOS_GRUPOS;
        }
        return nombreGrupo.trim();
    }

    private String normalizarCategoria(String categoria) {
        if (categoria == null || categoria.isBlank()) {
            return CATEGORIA_GENERAL;
        }
        return categoria.trim();
    }

    private BigDecimal aBigDecimal(Number valor) {
        if (valor == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (valor instanceof BigDecimal) {
            return ((BigDecimal) valor).setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(valor.doubleValue()).setScale(2, RoundingMode.HALF_UP);
    }

    private boolean coincideTexto(String valorCampo, String filtroNormalizado) {
        if (VALOR_TODOS.equalsIgnoreCase(filtroNormalizado)) {
            return true;
        }
        return valorCampo != null && valorCampo.trim().equalsIgnoreCase(filtroNormalizado);
    }

    private boolean coincideEstado(boolean saldado, String filtroEstado) {
        if (VALOR_TODOS.equalsIgnoreCase(filtroEstado)) {
            return true;
        }
        if ("SALDADO".equalsIgnoreCase(filtroEstado)
                || "SALDADOS".equalsIgnoreCase(filtroEstado)
                || "TRUE".equalsIgnoreCase(filtroEstado)) {
            return saldado;
        }
        if ("PENDIENTE".equalsIgnoreCase(filtroEstado)
                || "PENDIENTES".equalsIgnoreCase(filtroEstado)
                || "FALSE".equalsIgnoreCase(filtroEstado)) {
            return !saldado;
        }
        return true;
    }

    public void exportarAPdf(JasperPrint informe, String rutaDestinoPdf) throws JRException, IOException {
        if (informe == null) {
            throw new JRException("No hay ningún informe cargado para exportar a PDF.");
        }
        if (rutaDestinoPdf == null || rutaDestinoPdf.trim().isEmpty()) {
            throw new IOException("La ruta de destino del PDF no es válida.");
        }
        String rutaLimpia = rutaDestinoPdf.trim();
        Path destino = Path.of(rutaLimpia);
        if (Files.exists(destino) && !Files.isWritable(destino)) {
            throw new AccessDeniedException(rutaLimpia);
        }
        JasperExportManager.exportReportToPdfFile(informe, rutaLimpia);
    }

    public void generarDesdeJasperAsync(
            String rutaRecurso,
            Map<String, Object> parametros,
            List<?> datos,
            Consumer<JasperPrint> onExito,
            Consumer<String> onError) {
        EjecutorAsincrono.ejecutar(
                () -> generarDesdeJasper(rutaRecurso, parametros, datos),
                onExito,
                causa -> {
                    if (onError != null) {
                        onError.accept(obtenerMensajeControlado(causa));
                    }
                }
        );
    }

    public void generarDesdeJrxmlAsync(
            String rutaRecurso,
            Map<String, Object> parametros,
            List<?> datos,
            Consumer<JasperPrint> onExito,
            Consumer<String> onError) {
        EjecutorAsincrono.ejecutar(
                () -> generarDesdeJrxml(rutaRecurso, parametros, datos),
                onExito,
                causa -> {
                    if (onError != null) {
                        onError.accept(obtenerMensajeControlado(causa));
                    }
                }
        );
    }

    public void exportarAPdfAsync(
            JasperPrint informe,
            String rutaDestinoPdf,
            Runnable onExito,
            Consumer<String> onError) {
        EjecutorAsincrono.ejecutar(
                () -> {
                    exportarAPdf(informe, rutaDestinoPdf);
                    return null;
                },
                resultado -> {
                    if (onExito != null) {
                        onExito.run();
                    }
                },
                causa -> {
                    if (onError != null) {
                        onError.accept(obtenerMensajeControlado(causa));
                    }
                }
        );
    }

    String obtenerMensajeControlado(Throwable causa) {
        if (causa == null) {
            return "Error inesperado al generar el informe.";
        }
        Throwable actual = causa;
        Set<Throwable> visitados = new HashSet<>();
        IOException errorIo = null;
        JRException errorJr = null;

        while (actual != null && visitados.add(actual)) {
            if (actual instanceof FileNotFoundException || actual instanceof AccessDeniedException) {
                return "No se pudo guardar el archivo PDF. Comprueba que tienes permisos de escritura y que el fichero no es de solo lectura ni está abierto en otro programa.";
            }
            if (actual instanceof IOException && errorIo == null) {
                errorIo = (IOException) actual;
            }
            if (actual instanceof JRException && errorJr == null) {
                errorJr = (JRException) actual;
            }
            actual = actual.getCause();
        }

        if (errorIo != null) {
            return "Error de entrada/salida con el archivo del informe: " + obtenerDetalleSeguro(errorIo);
        }
        if (errorJr != null) {
            return "Error al procesar el informe JasperReports: " + obtenerDetalleSeguro(errorJr);
        }
        return "Error inesperado al generar el informe: " + obtenerDetalleSeguro(causa);
    }

    private String obtenerDetalleSeguro(Throwable error) {
        if (error == null || error.getMessage() == null || error.getMessage().isBlank()) {
            return "sin detalle adicional.";
        }
        return error.getMessage().trim();
    }
}
