package com.payclear.ui.components;

import com.payclear.ui.events.ExpenseCardListener;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.InputStream;
import java.io.Serializable;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Tarjeta Swing para mostrar un gasto compartido y notificar acciones del usuario.
 *
 * @author Equipo PayClear
 */
public class ExpenseCardPanel extends JPanel implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String PROP_EXPENSE_ID = "expenseId";
    public static final String PROP_TITLE = "title";
    public static final String PROP_AMOUNT = "amount";
    public static final String PROP_PAYER_NAME = "payerName";
    public static final String PROP_DATE_TEXT = "dateText";
    public static final String PROP_CATEGORY = "category";
    public static final String PROP_SETTLED = "settled";
    public static final String PROP_SELECTED = "selected";
    public static final String PROP_ACCENT_COLOR = "accentColor";

    private static final Color BORDE_NORMAL = new Color(0xD0D7DE);
    private static final Color FONDO_NORMAL = Color.WHITE;
    private static final Color FONDO_HOVER = new Color(0xF6FFFA);
    private static final Color BORDE_SELECCION = new Color(0x3C2A96);
    private static final Color FONDO_SELECCION = new Color(0xEEEDFF);
    private static final Color FONDO_SALDADO = new Color(0xE6F7EE);
    private static final Color FONDO_DESHABILITADO = new Color(0xF3F4F6);
    private static final Color ETIQUETA_PENDIENTE = new Color(0xFFF8C5);
    private static final Color ETIQUETA_SALDADO = new Color(0x1A7F37);
    private static final Color TEXTO = new Color(0x18201D);
    private static final Color TEXTO_SECUNDARIO = new Color(0x59665E);
    private static final Color COLOR_ICONO = new Color(0x173E34);
    private static final int ARCO = 12;
    private static final String RUTA_FUENTES = "com/payclear/ui/fonts/";

    private static boolean fuentesRegistradas = false;

    private String expenseId;
    private String title;
    private double amount;
    private String payerName;
    private String dateText;
    private String category;
    private boolean settled;
    private boolean selected;
    private Color accentColor;

    private boolean hover;
    private boolean ratonPulsado;

    private Color colorFondo;
    private Color colorBorde;
    private int grosorBorde;

    private final List<ExpenseCardListener> escuchadoresTarjeta;
    private final JLabel lblIcono;
    private final JLabel lblTitulo;
    private final JLabel lblDetalle;
    private final JLabel lblImporte;
    private final JLabel lblEstado;
    private final JButton btnSaldar;
    private final JButton btnEditar;
    private final JButton btnEliminar;

    public ExpenseCardPanel() {
        escuchadoresTarjeta = new ArrayList<>();
        registrarFuentes();

        expenseId = "";
        title = "Nuevo gasto";
        amount = 0.0;
        payerName = "Sin asignar";
        dateText = "--/--/----";
        category = "GENERAL";
        settled = false;
        selected = false;
        accentColor = new Color(56, 178, 139);

        lblIcono = new JLabel();
        lblTitulo = new JLabel();
        lblTitulo.setFont(new Font("Manrope", Font.BOLD, 15));
        lblTitulo.setForeground(TEXTO);
        lblDetalle = new JLabel();
        lblDetalle.setFont(new Font("DM Sans", Font.PLAIN, 12));
        lblDetalle.setForeground(TEXTO_SECUNDARIO);
        lblImporte = new JLabel("", SwingConstants.RIGHT);
        lblImporte.setFont(new Font("Manrope", Font.BOLD, 16));
        lblImporte.setForeground(TEXTO);
        lblEstado = new JLabel();
        lblEstado.setFont(new Font("DM Sans", Font.BOLD, 12));
        lblEstado.setOpaque(true);
        lblEstado.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

        btnSaldar = new JButton("Saldar");
        btnEditar = new JButton("Editar");
        btnEliminar = new JButton("Eliminar");
        prepararBoton(btnSaldar, "Marcar el gasto como saldado o pendiente");
        prepararBoton(btnEditar, "Editar el gasto");
        prepararBoton(btnEliminar, "Eliminar el gasto");

        JPanel centro = new JPanel(new GridLayout(2, 1, 0, 2));
        centro.setOpaque(false);
        centro.add(lblTitulo);
        centro.add(lblDetalle);

        JPanel filaEstado = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        filaEstado.setOpaque(false);
        filaEstado.add(lblEstado);
        JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        filaBotones.setOpaque(false);
        filaBotones.add(btnSaldar);
        filaBotones.add(btnEditar);
        filaBotones.add(btnEliminar);
        JPanel derecha = new JPanel(new GridLayout(3, 1, 0, 4));
        derecha.setOpaque(false);
        derecha.add(lblImporte);
        derecha.add(filaEstado);
        derecha.add(filaBotones);

        // El fondo redondeado se dibuja en paintComponent
        setOpaque(false);
        setLayout(new BorderLayout(12, 0));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        add(lblIcono, BorderLayout.WEST);
        add(centro, BorderLayout.CENTER);
        add(derecha, BorderLayout.EAST);

        setFocusable(true);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        prepararEventosDelUsuario();

        actualizarVista();
    }

    public ExpenseCardPanel(String expenseId, String title, double amount,
            String payerName, String dateText, boolean settled) {
        this();
        setExpenseId(expenseId);
        setTitle(title);
        setAmount(amount);
        setPayerName(payerName);
        setDateText(dateText);
        setSettled(settled);
    }

    public String getExpenseId() {
        return expenseId;
    }

    public void setExpenseId(String expenseId) {
        String anterior = this.expenseId;
        this.expenseId = (expenseId == null) ? "" : expenseId;
        firePropertyChange(PROP_EXPENSE_ID, anterior, this.expenseId);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        String anterior = this.title;
        this.title = limpiarTexto(title, "Nuevo gasto");
        firePropertyChange(PROP_TITLE, anterior, this.title);
        actualizarVista();
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        double anterior = this.amount;
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
            this.amount = 0.0;
        } else {
            this.amount = amount;
        }
        firePropertyChange(PROP_AMOUNT, anterior, this.amount);
        actualizarVista();
    }

    public String getPayerName() {
        return payerName;
    }

    public void setPayerName(String payerName) {
        String anterior = this.payerName;
        this.payerName = limpiarTexto(payerName, "Sin asignar");
        firePropertyChange(PROP_PAYER_NAME, anterior, this.payerName);
        actualizarVista();
    }

    public String getDateText() {
        return dateText;
    }

    public void setDateText(String dateText) {
        String anterior = this.dateText;
        this.dateText = limpiarTexto(dateText, "--/--/----");
        firePropertyChange(PROP_DATE_TEXT, anterior, this.dateText);
        actualizarVista();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        String anterior = this.category;
        this.category = normalizarCategoria(category);
        firePropertyChange(PROP_CATEGORY, anterior, this.category);
        actualizarVista();
    }

    public boolean isSettled() {
        return settled;
    }

    public void setSettled(boolean settled) {
        boolean anterior = this.settled;
        this.settled = settled;
        firePropertyChange(PROP_SETTLED, anterior, this.settled);
        actualizarVista();
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        boolean anterior = this.selected;
        this.selected = selected;
        firePropertyChange(PROP_SELECTED, anterior, this.selected);
        actualizarVista();
    }

    public Color getAccentColor() {
        return accentColor;
    }

    public void setAccentColor(Color accentColor) {
        if (accentColor == null) {
            return;
        }
        Color anterior = this.accentColor;
        this.accentColor = accentColor;
        firePropertyChange(PROP_ACCENT_COLOR, anterior, this.accentColor);
        actualizarVista();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (btnSaldar != null) {
            btnSaldar.setEnabled(enabled);
            btnEditar.setEnabled(enabled);
            btnEliminar.setEnabled(enabled);
        }
        if (!enabled) {
            hover = false;
            ratonPulsado = false;
        }
        actualizarVista();
    }

    protected boolean isHover() {
        return hover;
    }

    protected void setHover(boolean hover) {
        this.hover = hover;
        actualizarVista();
    }

    public void addExpenseCardListener(ExpenseCardListener listener) {
        if (listener != null && !escuchadoresTarjeta.contains(listener)) {
            escuchadoresTarjeta.add(listener);
        }
    }

    public void removeExpenseCardListener(ExpenseCardListener listener) {
        escuchadoresTarjeta.remove(listener);
    }

    private void prepararEventosDelUsuario() {
        MouseAdapter eventosRaton = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    setHover(true);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // Evita quitar hover cuando el cursor pasa a un botón hijo
                if (getMousePosition(true) == null) {
                    ratonPulsado = false;
                    setHover(false);
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled() && e.getSource() == ExpenseCardPanel.this && e.getButton() == MouseEvent.BUTTON1) {
                    ratonPulsado = true;
                    actualizarVista();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (ratonPulsado) {
                    ratonPulsado = false;
                    actualizarVista();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getSource() == ExpenseCardPanel.this && e.getButton() == MouseEvent.BUTTON1) {
                    avisarTarjetaSeleccionada();
                }
            }
        };
        addMouseListener(eventosRaton);
        btnSaldar.addMouseListener(eventosRaton);
        btnEditar.addMouseListener(eventosRaton);
        btnEliminar.addMouseListener(eventosRaton);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                    avisarTarjetaSeleccionada();
                }
            }
        });

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                actualizarVista();
            }

            @Override
            public void focusLost(FocusEvent e) {
                actualizarVista();
            }
        });

        btnSaldar.addActionListener(e -> avisarCambioDeSaldado(!settled));
        btnEditar.addActionListener(e -> avisarPeticionEditar());
        btnEliminar.addActionListener(e -> avisarPeticionEliminar());
    }

    protected void avisarTarjetaSeleccionada() {
        if (!isEnabled()) {
            return;
        }
        for (ExpenseCardListener escuchador : new ArrayList<>(escuchadoresTarjeta)) {
            escuchador.onCardSelected(expenseId);
        }
    }

    protected void avisarCambioDeSaldado(boolean estadoPedido) {
        if (!isEnabled()) {
            return;
        }
        for (ExpenseCardListener escuchador : new ArrayList<>(escuchadoresTarjeta)) {
            escuchador.onSettleToggled(expenseId, estadoPedido);
        }
    }

    protected void avisarPeticionEditar() {
        if (!isEnabled()) {
            return;
        }
        for (ExpenseCardListener escuchador : new ArrayList<>(escuchadoresTarjeta)) {
            escuchador.onEditRequested(expenseId);
        }
    }

    protected void avisarPeticionEliminar() {
        if (!isEnabled()) {
            return;
        }
        for (ExpenseCardListener escuchador : new ArrayList<>(escuchadoresTarjeta)) {
            escuchador.onDeleteRequested(expenseId);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (colorFondo == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(colorFondo);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARCO, ARCO);
        g2.setColor(colorBorde);
        g2.setStroke(new BasicStroke(grosorBorde));
        int m = grosorBorde / 2;
        g2.drawRoundRect(m, m, getWidth() - grosorBorde, getHeight() - grosorBorde, ARCO, ARCO);
        g2.dispose();
    }

    private void actualizarVista() {
        if (lblTitulo == null) {
            return;
        }
        NumberFormat euros = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES"));

        lblTitulo.setText(title);
        lblDetalle.setText("Pagado por: " + payerName + " · " + dateText);
        lblImporte.setText(euros.format(amount));
        lblIcono.setIcon(new IconoCategoria(category));
        lblIcono.setToolTipText("Categoría: " + category);

        if (settled) {
            lblEstado.setText("SALDADO");
            lblEstado.setBackground(ETIQUETA_SALDADO);
            lblEstado.setForeground(Color.WHITE);
            btnSaldar.setText("Deshacer");
        } else {
            lblEstado.setText("PENDIENTE");
            lblEstado.setBackground(ETIQUETA_PENDIENTE);
            lblEstado.setForeground(TEXTO);
            btnSaldar.setText("Saldar");
        }

        if (!isEnabled()) {
            colorFondo = FONDO_DESHABILITADO;
            colorBorde = BORDE_NORMAL;
            grosorBorde = 1;
        } else if (selected) {
            colorFondo = FONDO_SELECCION;
            colorBorde = BORDE_SELECCION;
            grosorBorde = 2;
        } else if (hover) {
            colorFondo = ratonPulsado ? FONDO_HOVER.darker() : FONDO_HOVER;
            colorBorde = accentColor;
            grosorBorde = 1;
        } else if (settled) {
            colorFondo = FONDO_SALDADO;
            colorBorde = accentColor;
            grosorBorde = 1;
        } else {
            colorFondo = FONDO_NORMAL;
            colorBorde = BORDE_NORMAL;
            grosorBorde = 1;
        }

        if (isEnabled() && !selected && isFocusOwner()) {
            colorBorde = accentColor;
            grosorBorde = 2;
        }

        getAccessibleContext().setAccessibleName(title + ", " + euros.format(amount)
                + ", " + lblEstado.getText().toLowerCase() + ", pagado por " + payerName);
        repaint();
    }

    private static String limpiarTexto(String valor, String porDefecto) {
        if (valor == null || valor.isBlank()) {
            return porDefecto;
        }
        return valor.trim();
    }

    private static String normalizarCategoria(String valor) {
        if (valor == null) {
            return "GENERAL";
        }
        String c = valor.trim().toUpperCase();
        return switch (c) {
            case "COMIDA", "TRANSPORTE", "CASA", "OCIO" -> c;
            default -> "GENERAL";
        };
    }

    private void prepararBoton(JButton boton, String descripcion) {
        boton.setToolTipText(descripcion);
        boton.getAccessibleContext().setAccessibleDescription(descripcion);
    }

    private static void registrarFuentes() {
        if (fuentesRegistradas) {
            return;
        }
        fuentesRegistradas = true;
        String[] archivos = {"Manrope-Bold.ttf", "DMSans-Regular.ttf", "DMSans-Bold.ttf"};
        for (String archivo : archivos) {
            try (InputStream in = ExpenseCardPanel.class.getClassLoader()
                    .getResourceAsStream(RUTA_FUENTES + archivo)) {
                if (in != null) {
                    Font fuente = Font.createFont(Font.TRUETYPE_FONT, in);
                    GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(fuente);
                }
            } catch (Exception e) {
                // Si no está el .ttf, se usa la fuente por defecto de Swing
            }
        }
    }

    private static class IconoCategoria implements Icon, Serializable {

        private static final long serialVersionUID = 1L;
        private static final int TAMANO = 32;
        private final String letras;

        IconoCategoria(String categoria) {
            this.letras = categoria.substring(0, 2);
        }

        @Override
        public int getIconWidth() {
            return TAMANO;
        }

        @Override
        public int getIconHeight() {
            return TAMANO;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(COLOR_ICONO);
            g2.fillOval(x, y, TAMANO, TAMANO);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Manrope", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (TAMANO - fm.stringWidth(letras)) / 2;
            int ty = y + (TAMANO - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(letras, tx, ty);
            g2.dispose();
        }
    }
}
