
package com.payclear.servicio;

/**
 *
 * @author Equipo PayClear
 */

import com.payclear.modelo.Expense;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.sf.jasperreports.engine.JasperPrint;

public class PruebaFiltrosInformes {

    public static void main(String[] args) throws Exception {
        ServicioInformes servicio = new ServicioInformes();
        List<Expense> datos = Arrays.asList(
                new Expense("g1", "Cena en restaurante", 50.0, "Guillermo", "22/11/2026", "COMIDA", false),
                new Expense("g2", "Compra compartida de piso", 40.0, "Jose Luis", "20/11/2026", "CASA", true),
                new Expense("g3", "Transporte / Taxi puntual", 20.0, "Jesus", "18/11/2026", "TRANSPORTE", false)
        );

        List<Expense> todosConNulos = servicio.filtrarGastos(datos, null, "", "Todos");
        List<Expense> filtroComidaPendiente = servicio.filtrarGastos(datos, "Guillermo", "COMIDA", "Pendiente");
        List<Expense> filtroSaldados = servicio.filtrarGastos(datos, "Todos", null, "Saldado");
        List<Expense> sinResultados = servicio.filtrarGastos(datos, "Nadie", "OCIO", "Saldado");

        Map<String, Object> paramsNulos = servicio.construirParametrosFiltro(null, "", "Todos", null);
        Map<String, Object> paramsConcretos = servicio.construirParametrosFiltro("Guillermo", "COMIDA", "Pendiente", "Piso Nervion");

        System.out.println("Todos (con null/vacio/Todos): " + todosConNulos.size());
        System.out.println("Guillermo + COMIDA + Pendiente: " + filtroComidaPendiente.size() + " -> " + filtroComidaPendiente.get(0).getTitle());
        System.out.println("Solo Saldados: " + filtroSaldados.size() + " -> " + filtroSaldados.get(0).getPayerName());
        System.out.println("Sin resultados: " + sinResultados.size());
        System.out.println("Params con nulos normalizados: " + paramsNulos);
        System.out.println("Params concretos: " + paramsConcretos);

        JasperPrint informeFiltrado = servicio.generarInformeFiltrado(
                "/resources/reports/prueba_pipeline.jasper",
                datos,
                "Guillermo",
                "COMIDA",
                "Pendiente",
                "Piso Nervion"
        );
        System.out.println("Paginas JRBeanCollectionDataSource: " + informeFiltrado.getPages().size());

        JasperPrint informeJson = servicio.generarDesdeJsonRecurso(
                "/resources/reports/prueba_pipeline.jasper",
                "/resources/reports/backup_gastos_ejemplo.json",
                "gastos",
                paramsConcretos
        );
        System.out.println("Paginas JsonDataSource: " + informeJson.getPages().size());
    }
}