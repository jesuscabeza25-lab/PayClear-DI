
package com.payclear.servicio;

/**
 *
 * @author Equipo PayClear
 */

import java.awt.BorderLayout;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.swing.JRViewer;

public class PruebaInformes {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame("Prueba JRViewer");
            ventana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            ventana.setSize(850, 600);
            ventana.setLocationRelativeTo(null);
            ventana.add(new JLabel("Generando informe...", SwingConstants.CENTER), BorderLayout.CENTER);
            ventana.setVisible(true);

            ServicioInformes servicio = new ServicioInformes();
            Map<String, Object> params = new HashMap<>();
            params.put("TITULO_INFORME", "PayClear - Tubería OK: áéíóú ñ €");

            servicio.generarDesdeJasperAsync(
                    "/resources/reports/prueba_pipeline.jasper",
                    params,
                    Collections.emptyList(),
                    informe -> {
                        JRViewer visor = new JRViewer(informe);
                        ventana.getContentPane().removeAll();
                        ventana.getContentPane().add(visor, BorderLayout.CENTER);
                        ventana.revalidate();
                        ventana.repaint();

                        servicio.exportarAPdfAsync(
                                informe,
                                "prueba_payclear.pdf",
                                () -> JOptionPane.showMessageDialog(ventana, "PDF generado correctamente."),
                                error -> JOptionPane.showMessageDialog(ventana, error, "Error PDF", JOptionPane.ERROR_MESSAGE)
                        );
                    },
                    error -> {
                        JOptionPane.showMessageDialog(ventana, error, "Error Informe", JOptionPane.ERROR_MESSAGE);
                        ventana.dispose();
                    }
            );
        });
    }
}