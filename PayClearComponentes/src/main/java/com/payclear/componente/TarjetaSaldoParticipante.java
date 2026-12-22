package com.payclear.componente;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.Serializable;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Tarjeta Swing que muestra el nombre y el saldo de un participante.
 *
 * @author Equipo PayClear
 */
public class TarjetaSaldoParticipante extends JPanel implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String PROP_NOMBRE = "nombreParticipante";
    public static final String PROP_SALDO = "saldoActual";

    // Umbral de medio céntimo para considerar el saldo saldado pese a redondeos
    public static final double TOLERANCIA = 0.005;

    public enum Estado {
        ACREEDOR,
        DEUDOR,
        SALDADO
    }

    private String nombreParticipante;
    private double saldoActual;
    private Color colorAcreedor;
    private Color colorDeudor;
    private Color colorSaldado;

    private final List<ActionListener> actionListeners;
    private boolean hover;
    private boolean presionado;

    private final JLabel lblNombre;
    private final JLabel lblImporte;

    public TarjetaSaldoParticipante() {
        actionListeners = new ArrayList<>();
        hover = false;
        presionado = false;

        nombreParticipante = "Participante";
        saldoActual = 0.0;
        colorAcreedor = new Color(0x11734F);
        colorDeudor = new Color(0xB53C3C);
        colorSaldado = new Color(0x59665E);
        setPreferredSize(new Dimension(220, 90));
        setOpaque(true);
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        lblNombre = new JLabel();
        lblImporte = new JLabel();
        lblNombre.setForeground(Color.WHITE);
        lblImporte.setForeground(Color.WHITE);
        lblNombre.setFont(lblNombre.getFont().deriveFont(Font.BOLD, 15f));
        lblImporte.setFont(lblImporte.getFont().deriveFont(14f));

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        add(lblNombre, BorderLayout.NORTH);
        add(lblImporte, BorderLayout.SOUTH);

        inicializarEventosInteraccion();
        actualizarVista();
    }

    private void inicializarEventosInteraccion() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    hover = true;
                    actualizarEstiloInteraccion();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                presionado = false;
                actualizarEstiloInteraccion();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled() && SwingUtilities.isLeftMouseButton(e)) {
                    presionado = true;
                    requestFocusInWindow();
                    actualizarEstiloInteraccion();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (presionado) {
                    presionado = false;
                    actualizarEstiloInteraccion();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (isEnabled() && SwingUtilities.isLeftMouseButton(e)) {
                    dispararActionEvent();
                }
            }
        });

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                actualizarEstiloInteraccion();
            }

            @Override
            public void focusLost(FocusEvent e) {
                presionado = false;
                actualizarEstiloInteraccion();
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (isEnabled() && (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE)) {
                    presionado = true;
                    actualizarEstiloInteraccion();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (presionado && (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE)) {
                    presionado = false;
                    actualizarEstiloInteraccion();
                    if (isEnabled()) {
                        dispararActionEvent();
                    }
                }
            }
        });
    }

    public String getNombreParticipante() {
        return nombreParticipante;
    }

    public void setNombreParticipante(String nombreParticipante) {
        if (nombreParticipante == null || nombreParticipante.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo ni vacio");
        }
        String anterior = this.nombreParticipante;
        this.nombreParticipante = nombreParticipante;
        firePropertyChange(PROP_NOMBRE, anterior, this.nombreParticipante);
        actualizarVista();
    }

    public double getSaldoActual() {
        return saldoActual;
    }

    public void setSaldoActual(double saldoActual) {
        double anterior = this.saldoActual;
        this.saldoActual = saldoActual;
        firePropertyChange(PROP_SALDO, anterior, saldoActual);
        actualizarVista();
    }

    public Color getColorAcreedor() {
        return colorAcreedor;
    }

    public void setColorAcreedor(Color colorAcreedor) {
        if (colorAcreedor == null) {
            throw new IllegalArgumentException("El color de acreedor no puede ser nulo");
        }
        this.colorAcreedor = colorAcreedor;
        actualizarVista();
    }

    public Color getColorDeudor() {
        return colorDeudor;
    }

    public void setColorDeudor(Color colorDeudor) {
        if (colorDeudor == null) {
            throw new IllegalArgumentException("El color de deudor no puede ser nulo");
        }
        this.colorDeudor = colorDeudor;
        actualizarVista();
    }

    public Color getColorSaldado() {
        return colorSaldado;
    }

    public void setColorSaldado(Color colorSaldado) {
        if (colorSaldado == null) {
            throw new IllegalArgumentException("El color de saldado no puede ser nulo");
        }
        this.colorSaldado = colorSaldado;
        actualizarVista();
    }

    public Estado getEstado() {
        if (saldoActual > TOLERANCIA) {
            return Estado.ACREEDOR;
        }
        if (saldoActual < -TOLERANCIA) {
            return Estado.DEUDOR;
        }
        return Estado.SALDADO;
    }

    public Color getColorEstado() {
        return switch (getEstado()) {
            case ACREEDOR -> colorAcreedor;
            case DEUDOR -> colorDeudor;
            case SALDADO -> colorSaldado;
        };
    }

    private void actualizarVista() {
        NumberFormat formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES"));
        String importe = formato.format(Math.abs(saldoActual));

        lblNombre.setText(nombreParticipante);
        lblImporte.setText(switch (getEstado()) {
            case ACREEDOR -> "+ Le deben " + importe;
            case DEUDOR -> "- Debe " + importe;
            case SALDADO -> "✓ Saldado";
        });

        getAccessibleContext().setAccessibleName("Tarjeta de saldo de " + nombreParticipante);
        getAccessibleContext().setAccessibleDescription(
                "Participante " + nombreParticipante + ", " + lblImporte.getText()
                + ". Pulse Intro o Espacio para seleccionar."
        );

        actualizarEstiloInteraccion();
    }

    private void actualizarEstiloInteraccion() {
        Color base = getColorEstado();

        if (presionado) {
            setBackground(base.darker());
        } else if (hover) {
            setBackground(aclararColor(base, 18));
        } else {
            setBackground(base);
        }

        // Compensa el grosor del borde para mantener el margen interior (12, 14, 12, 14)
        if (hasFocus()) {
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.WHITE, 2),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
            ));
        } else if (hover || presionado) {
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 255, 255, 180), 1),
                    BorderFactory.createEmptyBorder(11, 13, 11, 13)
            ));
        } else {
            setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        }

        repaint();
    }

    private Color aclararColor(Color color, int incremento) {
        int r = Math.min(255, color.getRed() + incremento);
        int g = Math.min(255, color.getGreen() + incremento);
        int b = Math.min(255, color.getBlue() + incremento);
        return new Color(r, g, b);
    }

    public void addActionListener(ActionListener listener) {
        if (listener != null && !actionListeners.contains(listener)) {
            actionListeners.add(listener);
        }
    }

    public void removeActionListener(ActionListener listener) {
        if (listener != null) {
            actionListeners.remove(listener);
        }
    }

    protected void dispararActionEvent() {
        ActionEvent evento = new ActionEvent(
                this,
                ActionEvent.ACTION_PERFORMED,
                nombreParticipante
        );
        for (ActionListener listener : new ArrayList<>(actionListeners)) {
            listener.actionPerformed(evento);
        }
    }
}
