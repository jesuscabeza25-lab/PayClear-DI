package VistaPrincipal;

import com.payclear.modelo.Expense;
import com.payclear.servicio.ServicioInformes;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.swing.JRViewer;

public class PanelInformes extends JPanel {

    private final ServicioInformes servicioInformes = new ServicioInformes();
    private JasperPrint informeActual;
    private List<Expense> listaGastos = new ArrayList<>();
    private String nombreGrupoActual = "Piso compartido";

    private JComboBox<String> cmbParticipante;
    private JComboBox<String> cmbCategoria;
    private JComboBox<String> cmbEstado;
    private JButton btnGenerarInforme;
    private JButton btnExportarPdf;
    private JPanel pnlContenedorVisor;
    private JProgressBar pgbCarga;
    private JLabel lblMensajeEstado;

    public PanelInformes() {
        inicializarInterfaz();
        cargarDatosDemoSiVacio();
    }

    private void inicializarInterfaz() {
        setBackground(new Color(243, 245, 244));
        setLayout(new BorderLayout(0, 14));

        // 1. Barra superior de filtros y botones
        JPanel pnlBarraSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        pnlBarraSuperior.setBackground(Color.WHITE);
        pnlBarraSuperior.setBorder(BorderFactory.createLineBorder(new Color(221, 227, 224), 1, true));

        Font fuenteLabel = new Font("Segoe UI", Font.BOLD, 12);
        Color colorTexto = new Color(15, 43, 38);

        JLabel lblPart = new JLabel("Participante:");
        lblPart.setFont(fuenteLabel);
        lblPart.setForeground(colorTexto);
        cmbParticipante = new JComboBox<>(new String[]{"Todos", "Guillermo", "José Luis", "Jesús", "Pablo"});

        JLabel lblCat = new JLabel("Categoría:");
        lblCat.setFont(fuenteLabel);
        lblCat.setForeground(colorTexto);
        cmbCategoria = new JComboBox<>(new String[]{"Todos", "COMIDA", "CASA", "TRANSPORTE", "SUMINISTROS", "OCIO"});

        JLabel lblEst = new JLabel("Estado:");
        lblEst.setFont(fuenteLabel);
        lblEst.setForeground(colorTexto);
        cmbEstado = new JComboBox<>(new String[]{"Todos", "Saldado", "Pendiente"});

        btnGenerarInforme = new JButton("Generar informe");
        btnGenerarInforme.setBackground(new Color(15, 43, 38));
        btnGenerarInforme.setForeground(Color.WHITE);
        btnGenerarInforme.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGenerarInforme.setFocusPainted(false);
        btnGenerarInforme.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGenerarInforme.setPreferredSize(new Dimension(145, 34));
        btnGenerarInforme.addActionListener(e -> generarInforme());

        btnExportarPdf = new JButton("Exportar a PDF");
        btnExportarPdf.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnExportarPdf.setForeground(new Color(21, 102, 56));
        btnExportarPdf.setFocusPainted(false);
        btnExportarPdf.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExportarPdf.setPreferredSize(new Dimension(135, 34));
        btnExportarPdf.setEnabled(false);
        btnExportarPdf.addActionListener(e -> exportarPdf());

        pnlBarraSuperior.add(lblPart);
        pnlBarraSuperior.add(cmbParticipante);
        pnlBarraSuperior.add(lblCat);
        pnlBarraSuperior.add(cmbCategoria);
        pnlBarraSuperior.add(lblEst);
        pnlBarraSuperior.add(cmbEstado);
        pnlBarraSuperior.add(btnGenerarInforme);
        pnlBarraSuperior.add(btnExportarPdf);

        add(pnlBarraSuperior, BorderLayout.NORTH);

        // 2. Contenedor central donde se incrustará el JRViewer
        pnlContenedorVisor = new JPanel(new BorderLayout());
        pnlContenedorVisor.setBackground(Color.WHITE);
        pnlContenedorVisor.setBorder(BorderFactory.createLineBorder(new Color(221, 227, 224), 1, true));

        JLabel lblPlaceholder = new JLabel("Selecciona los filtros y pulsa 'Generar informe' para ver la vista previa.", JLabel.CENTER);
        lblPlaceholder.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblPlaceholder.setForeground(new Color(107, 122, 117));
        pnlContenedorVisor.add(lblPlaceholder, BorderLayout.CENTER);

        add(pnlContenedorVisor, BorderLayout.CENTER);

        // 3. Barra inferior de progreso y mensajes
        JPanel pnlEstadoInforme = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        pnlEstadoInforme.setBackground(new Color(243, 245, 244));

        pgbCarga = new JProgressBar();
        pgbCarga.setIndeterminate(true);
        pgbCarga.setPreferredSize(new Dimension(150, 16));
        pgbCarga.setVisible(false);

        lblMensajeEstado = new JLabel("Listo para generar informe.");
        lblMensajeEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMensajeEstado.setForeground(new Color(91, 107, 102));

        pnlEstadoInforme.add(pgbCarga);
        pnlEstadoInforme.add(lblMensajeEstado);

        add(pnlEstadoInforme, BorderLayout.SOUTH);
    }

    public void setDatosInforme(List<Expense> gastos, String nombreGrupo) {
        if (gastos != null) {
            this.listaGastos = new ArrayList<>(gastos);
        }
        if (nombreGrupo != null && !nombreGrupo.isBlank()) {
            this.nombreGrupoActual = nombreGrupo;
        }
    }
    
    private void setControlesActivos(boolean activo) {
    cmbParticipante.setEnabled(activo);
    cmbCategoria.setEnabled(activo);
    cmbEstado.setEnabled(activo);
    btnGenerarInforme.setEnabled(activo);
    btnExportarPdf.setEnabled(activo && informeActual != null);
}

    private void cargarDatosDemoSiVacio() {
        if (listaGastos.isEmpty()) {
            listaGastos.add(new Expense("g1", "Compra supermercado", 45.0, "Guillermo", "22/11/2026", "COMIDA", true));
            listaGastos.add(new Expense("g2", "Factura luz / gas", 60.0, "José Luis", "20/11/2026", "SUMINISTROS", false));
            listaGastos.add(new Expense("g3", "Productos limpieza", 25.0, "Jesús", "18/11/2026", "CASA", false));
        }
    }

    private void generarInforme() {
        String participante = String.valueOf(cmbParticipante.getSelectedItem());
        String categoria = String.valueOf(cmbCategoria.getSelectedItem());
        String estado = String.valueOf(cmbEstado.getSelectedItem());

        setControlesActivos(false);
        pgbCarga.setVisible(true);
        lblMensajeEstado.setText("Generando informe...");

        servicioInformes.generarInformeFiltradoAsync(
                "/resources/reports/informe_gastos_payclear.jasper",
                listaGastos,
                participante,
                categoria,
                estado,
                nombreGrupoActual,
                jasperPrint -> {
                    this.informeActual = jasperPrint;
                    pnlContenedorVisor.removeAll();
                    JRViewer visor = new JRViewer(jasperPrint);
                    pnlContenedorVisor.add(visor, BorderLayout.CENTER);
                    pnlContenedorVisor.revalidate();
                    pnlContenedorVisor.repaint();

                    pgbCarga.setVisible(false);
                    setControlesActivos(true);
                    lblMensajeEstado.setText("Informe generado (" + jasperPrint.getPages().size() + " páginas).");
                },
                mensajeError -> {
                    pgbCarga.setVisible(false);
                    setControlesActivos(true);
                    lblMensajeEstado.setText("Error al generar el informe.");
                    JOptionPane.showMessageDialog(this, mensajeError, "Error de informe", JOptionPane.ERROR_MESSAGE);
                }
        );
    }

private void exportarPdf() {
        if (informeActual == null) {
            return;
        }
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar informe como PDF");
        selector.setSelectedFile(new File("Informe_PayClear.pdf"));
        selector.setFileFilter(new FileNameExtensionFilter("Archivos PDF (*.pdf)", "pdf"));

        if (selector.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.nio.file.Path rutaSeleccionada = selector.getSelectedFile().toPath();
            String nombreArchivo = rutaSeleccionada.getFileName().toString();
            if (!nombreArchivo.toLowerCase().endsWith(".pdf")) {
                rutaSeleccionada = rutaSeleccionada.resolveSibling(nombreArchivo + ".pdf");
            }
            final java.nio.file.Path rutaFinal = java.nio.file.Paths.get(rutaSeleccionada.toAbsolutePath().toString());

            btnExportarPdf.setEnabled(false);
            pgbCarga.setVisible(true);
            lblMensajeEstado.setText("Exportando PDF...");

            servicioInformes.exportarAPdfAsync(
                    informeActual,
                    rutaFinal.toString(),
                    () -> {
                        pgbCarga.setVisible(false);
                        btnExportarPdf.setEnabled(true);
                        lblMensajeEstado.setText("PDF exportado en: " + rutaFinal);

                        int opcion = JOptionPane.showConfirmDialog(
                                this,
                                "Informe exportado correctamente en:\n" + rutaFinal + "\n\n¿Deseas abrir el PDF ahora?",
                                "Exportación completada",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        if (opcion == JOptionPane.YES_OPTION && java.awt.Desktop.isDesktopSupported()) {
                            try {
                                java.awt.Desktop.getDesktop().open(rutaFinal.toFile());
                            } catch (java.io.IOException ex) {
                                JOptionPane.showMessageDialog(this, "No se pudo abrir el visor de PDF: " + ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
                            }
                        }
                    },
                    mensajeError -> {
                        pgbCarga.setVisible(false);
                        btnExportarPdf.setEnabled(true);
                        lblMensajeEstado.setText("Error al exportar el PDF.");
                        JOptionPane.showMessageDialog(this, mensajeError, "Error al exportar", JOptionPane.ERROR_MESSAGE);
                    }
            );
        }
    }
}