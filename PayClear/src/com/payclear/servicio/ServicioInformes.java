
package com.payclear.servicio;

/**
 *
 * @author Equipo PayClear
 */

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.util.JRLoader;

public class ServicioInformes {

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
        Map<String, Object> paramsSeguros = (parametros != null) ? new HashMap<>(parametros) : new HashMap<>();
        List<?> listaSegura = (datos != null) ? datos : Collections.emptyList();
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(listaSegura);
        return JasperFillManager.fillReport(reporte, paramsSeguros, dataSource);
    }

    public void exportarAPdf(JasperPrint informe, String rutaDestinoPdf) throws JRException, IOException {
        if (informe == null) {
            throw new JRException("No hay ningún informe cargado para exportar a PDF.");
        }
        if (rutaDestinoPdf == null || rutaDestinoPdf.trim().isEmpty()) {
            throw new IOException("La ruta de destino del PDF no es válida.");
        }
        JasperExportManager.exportReportToPdfFile(informe, rutaDestinoPdf);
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

    private String obtenerMensajeControlado(Throwable causa) {
        if (causa instanceof JRException) {
            return "Error al procesar el informe JasperReports: " + causa.getMessage();
        }
        if (causa instanceof IOException) {
            return "Error de entrada/salida con el archivo del informe: " + causa.getMessage();
        }
        return "Error inesperado al generar el informe: " + causa.getMessage();
    }
}