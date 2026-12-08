
package com.payclear.servicio;

/**
 *
 * @author Equipo PayClear
 */

import java.awt.Dialog;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.swing.JRViewer;

public class PruebaInformes {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ServicioInformes servicio = new ServicioInformes();
            Map<String, Object> params = new HashMap<>();
            params.put("TITULO_INFORME", "PayClear - Tubería OK: áéíóú ñ €");

            servicio.generarDesdeJasperAsync(
                    "/resources/reports/prueba_pipeline.jasper",
                    params,
                    Collections.emptyList(),
                    informe -> {
                        JRViewer visor = new JRViewer(informe);
                        JDialog dialogo = new JDialog((java.awt.Frame) null, "Prueba JRViewer", Dialog.ModalityType.APPLICATION_MODAL);
                        dialogo.setSize(850, 600);
                        dialogo.setLocationRelativeTo(null);
                        dialogo.setContentPane(visor);

                        servicio.exportarAPdfAsync(
                                informe,
                                "prueba_payclear.pdf",
                                () -> JOptionPane.showMessageDialog(dialogo, "PDF generado correctamente."),
                                error -> JOptionPane.showMessageDialog(dialogo, error, "Error PDF", JOptionPane.ERROR_MESSAGE)
                        );

                        dialogo.setVisible(true);
                    },
                    error -> JOptionPane.showMessageDialog(null, error, "Error Informe", JOptionPane.ERROR_MESSAGE)
            );
        });
    }
}