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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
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
 * Tarjeta visual que muestra un gasto compartido de PayClear.
 * <p>
 * Enseña el concepto, el importe, quién pagó, la fecha, la categoría y si
 * el gasto está pendiente o saldado. Solo pinta datos y avisa de lo que
 * hace el usuario: nunca lee ni guarda ficheros. Es un JavaBean, así que
 * se puede usar desde código o desde la paleta de Matisse.
 * </p>
 *
 * @author Equipo PayClear
 * @version 1.0
 * @see ExpenseCardListener
 */
public class ExpenseCardPanel extends JPanel implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Nombre de la propiedad expenseId en los avisos de cambio. */
    public static final String PROP_EXPENSE_ID = "expenseId";
    /** Nombre de la propiedad title en los avisos de cambio. */
    public static final String PROP_TITLE = "title";
    /** Nombre de la propiedad amount en los avisos de cambio. */
    public static final String PROP_AMOUNT = "amount";
    /** Nombre de la propiedad payerName en los avisos de cambio. */
    public static final String PROP_PAYER_NAME = "payerName";
    /** Nombre de la propiedad dateText en los avisos de cambio. */
    public static final String PROP_DATE_TEXT = "dateText";
    /** Nombre de la propiedad category en los avisos de cambio. */
    public static final String PROP_CATEGORY = "category";
    /** Nombre de la propiedad settled en los avisos de cambio. */
    public static final String PROP_SETTLED = "settled";
    /** Nombre de la propiedad selected en los avisos de cambio. */
    public static final String PROP_SELECTED = "selected";
    /** Nombre de la propiedad accentColor en los avisos de cambio. */
    public static final String PROP_ACCENT_COLOR = "accentColor";

    // Colores de la especificación de la T-3.1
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

    // Propiedades del componente
    private String expenseId;
    private String title;
    private double amount;
    private String payerName;
    private String dateText;
    private String category;
    private boolean settled;
    private boolean selected;
    private Color accentColor;

    // Lo activa la T-3.3 al pasar el ratón
    private boolean hover;
    // T-3.3: el botón del ratón está pulsado encima de la tarjeta
    private boolean ratonPulsado;

    // Cómo se pinta ahora mismo
    private Color colorFondo;
    private Color colorBorde;
    private int grosorBorde;

    private final PropertyChangeSupport propertySupport;
    // T-3.3: los que escuchan lo que hace el usuario con la tarjeta
    private final List<ExpenseCardListener> escuchadoresTarjeta;
    private final JLabel lblIcono;
    private final JLabel lblTitulo;
    private final JLabel lblDetalle;
    private final JLabel lblImporte;
    private final JLabel lblEstado;
    private final JButton btnSaldar;
    private final JButton btnEditar;
    private final JButton btnEliminar;

    /**
     * Crea una tarjeta con los valores por defecto: "Nuevo gasto", 0,00 €,
     * "Sin asignar", sin fecha, categoría GENERAL y pendiente.
     */
    public ExpenseCardPanel() {
        propertySupport = new PropertyChangeSupport(this);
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

        // Centro: título y "Pagado por · fecha"
        JPanel centro = new JPanel(new GridLayout(2, 1, 0, 2));
        centro.setOpaque(false);
        centro.add(lblTitulo);
        centro.add(lblDetalle);

        // Derecha: importe, etiqueta de estado y botones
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

        // La tarjeta pinta su propio fondo redondeado (paintComponent)
        setOpaque(false);
        setLayout(new BorderLayout(12, 0));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        add(lblIcono, BorderLayout.WEST);
        add(centro, BorderLayout.CENTER);
        add(derecha, BorderLayout.EAST);

        // T-3.3: se puede llegar con Tab y el cursor es una mano
        setFocusable(true);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        prepararEventosDelUsuario();

        actualizarVista();
    }

    /**
     * Crea una tarjeta con los datos de un gasto.
     * Los datos que no valen se cambian por su valor por defecto.
     *
     * @param expenseId id del gasto
     * @param title     concepto del gasto
     * @param amount    importe en euros; si es negativo se muestra 0,00 €
     * @param payerName nombre de quien pagó
     * @param dateText  fecha como texto, por ejemplo 22/11/2026
     * @param settled   {@code true} si ya está saldado
     */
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

    // ---------- Getters y setters ----------

    /**
     * Devuelve el id del gasto (no se muestra en pantalla).
     *
     * @return el id del gasto
     */
    public String getExpenseId() {
        return expenseId;
    }

    /**
     * Cambia el id del gasto.
     *
     * @param expenseId nuevo id; si es nulo se guarda vacío
     */
    public void setExpenseId(String expenseId) {
        String anterior = this.expenseId;
        this.expenseId = (expenseId == null) ? "" : expenseId;
        propertySupport.firePropertyChange(PROP_EXPENSE_ID, anterior, this.expenseId);
    }

    /**
     * Devuelve el concepto del gasto.
     *
     * @return el título
     */
    public String getTitle() {
        return title;
    }

    /**
     * Cambia el concepto del gasto.
     *
     * @param title nuevo título; si está vacío se usa "Nuevo gasto"
     */
    public void setTitle(String title) {
        String anterior = this.title;
        this.title = limpiarTexto(title, "Nuevo gasto");
        propertySupport.firePropertyChange(PROP_TITLE, anterior, this.title);
        actualizarVista();
    }

    /**
     * Devuelve el importe del gasto.
     *
     * @return el importe en euros, siempre 0 o mayor
     */
    public double getAmount() {
        return amount;
    }

    /**
     * Cambia el importe del gasto (CA-03).
     *
     * @param amount nuevo importe; si es negativo o no es un número se guarda 0
     */
    public void setAmount(double amount) {
        double anterior = this.amount;
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
            this.amount = 0.0;
        } else {
            this.amount = amount;
        }
        propertySupport.firePropertyChange(PROP_AMOUNT, anterior, this.amount);
        actualizarVista();
    }

    /**
     * Devuelve el nombre de quien pagó.
     *
     * @return el pagador
     */
    public String getPayerName() {
        return payerName;
    }

    /**
     * Cambia el nombre de quien pagó.
     *
     * @param payerName nuevo pagador; si está vacío se usa "Sin asignar"
     */
    public void setPayerName(String payerName) {
        String anterior = this.payerName;
        this.payerName = limpiarTexto(payerName, "Sin asignar");
        propertySupport.firePropertyChange(PROP_PAYER_NAME, anterior, this.payerName);
        actualizarVista();
    }

    /**
     * Devuelve la fecha del gasto.
     *
     * @return la fecha como texto
     */
    public String getDateText() {
        return dateText;
    }

    /**
     * Cambia la fecha del gasto.
     *
     * @param dateText nueva fecha; si está vacía se usa "--/--/----"
     */
    public void setDateText(String dateText) {
        String anterior = this.dateText;
        this.dateText = limpiarTexto(dateText, "--/--/----");
        propertySupport.firePropertyChange(PROP_DATE_TEXT, anterior, this.dateText);
        actualizarVista();
    }

    /**
     * Devuelve la categoría del gasto.
     *
     * @return GENERAL, COMIDA, TRANSPORTE, CASA u OCIO
     */
    public String getCategory() {
        return category;
    }

    /**
     * Cambia la categoría y, con ella, el icono de la izquierda.
     *
     * @param category nueva categoría; si no es conocida se usa GENERAL
     */
    public void setCategory(String category) {
        String anterior = this.category;
        this.category = normalizarCategoria(category);
        propertySupport.firePropertyChange(PROP_CATEGORY, anterior, this.category);
        actualizarVista();
    }

    /**
     * Indica si el gasto está saldado.
     *
     * @return {@code true} si está saldado
     */
    public boolean isSettled() {
        return settled;
    }

    /**
     * Marca el gasto como saldado o pendiente.
     *
     * @param settled {@code true} para saldado
     */
    public void setSettled(boolean settled) {
        boolean anterior = this.settled;
        this.settled = settled;
        propertySupport.firePropertyChange(PROP_SETTLED, anterior, this.settled);
        actualizarVista();
    }

    /**
     * Indica si la tarjeta está seleccionada.
     *
     * @return {@code true} si está seleccionada
     */
    public boolean isSelected() {
        return selected;
    }

    /**
     * Selecciona la tarjeta o le quita la selección (borde morado).
     *
     * @param selected {@code true} para seleccionarla
     */
    public void setSelected(boolean selected) {
        boolean anterior = this.selected;
        this.selected = selected;
        propertySupport.firePropertyChange(PROP_SELECTED, anterior, this.selected);
        actualizarVista();
    }

    /**
     * Devuelve el color de acento (borde en hover y en saldado).
     *
     * @return el color de acento
     */
    public Color getAccentColor() {
        return accentColor;
    }

    /**
     * Cambia el color de acento.
     *
     * @param accentColor nuevo color; si es nulo se ignora
     */
    public void setAccentColor(Color accentColor) {
        if (accentColor == null) {
            return;
        }
        Color anterior = this.accentColor;
        this.accentColor = accentColor;
        propertySupport.firePropertyChange(PROP_ACCENT_COLOR, anterior, this.accentColor);
        actualizarVista();
    }

    /**
     * Activa o desactiva la tarjeta. Desactivada se pone gris y sus botones
     * dejan de funcionar (CA-06).
     *
     * @param enabled {@code false} para bloquearla
     */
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

    /**
     * Indica si el ratón está encima (lo usa la T-3.3).
     *
     * @return {@code true} si el ratón está encima
     */
    protected boolean isHover() {
        return hover;
    }

    /**
     * Marca si el ratón está encima (lo usa la T-3.3).
     *
     * @param hover {@code true} si el ratón está encima
     */
    protected void setHover(boolean hover) {
        this.hover = hover;
        actualizarVista();
    }

    // ---------- Eventos (T-3.3) ----------

    /**
     * Apunta un escuchador para enterarse de las acciones del usuario.
     * Si es nulo o ya estaba apuntado no se añade.
     *
     * @param listener el escuchador
     */
    public void addExpenseCardListener(ExpenseCardListener listener) {
        if (listener != null && !escuchadoresTarjeta.contains(listener)) {
            escuchadoresTarjeta.add(listener);
        }
    }

    /**
     * Quita un escuchador.
     *
     * @param listener el escuchador
     */
    public void removeExpenseCardListener(ExpenseCardListener listener) {
        escuchadoresTarjeta.remove(listener);
    }

    /**
     * Conecta el ratón, el teclado, el foco y los botones de la tarjeta.
     */
    private void prepararEventosDelUsuario() {
        // Ratón: hover al entrar y salir, y clic para seleccionar
        MouseAdapter eventosRaton = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    setHover(true);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // Si pasa a un botón de la tarjeta, el ratón sigue dentro
                if (getMousePosition(true) == null) {
                    ratonPulsado = false;
                    setHover(false);
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                // Al pulsar, la tarjeta se oscurece un poco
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

        // Teclado: con el foco en la tarjeta, Intro o Espacio la seleccionan
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                    avisarTarjetaSeleccionada();
                }
            }
        });

        // Foco: se repinta para que se vea el borde cuando tiene el foco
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

        // Botones: se mira cuál se ha pulsado y se avisa
        ActionListener pulsacionBotones = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (e.getSource() == btnSaldar) {
                    avisarCambioDeSaldado(!settled);
                } else if (e.getSource() == btnEditar) {
                    avisarPeticionEditar();
                } else if (e.getSource() == btnEliminar) {
                    avisarPeticionEliminar();
                }
            }
        };
        btnSaldar.addActionListener(pulsacionBotones);
        btnEditar.addActionListener(pulsacionBotones);
        btnEliminar.addActionListener(pulsacionBotones);
    }

    /**
     * Avisa de que se ha seleccionado la tarjeta. Deshabilitada no avisa (CA-06).
     */
    protected void avisarTarjetaSeleccionada() {
        if (!isEnabled()) {
            return;
        }
        for (ExpenseCardListener escuchador : escuchadoresTarjeta) {
            escuchador.onCardSelected(expenseId);
        }
    }

    /**
     * Avisa de que se quiere saldar o deshacer el gasto. La tarjeta no cambia
     * sola: el controlador guarda el cambio y luego llama a setSettled.
     *
     * @param estadoPedido el estado que pide el usuario
     */
    protected void avisarCambioDeSaldado(boolean estadoPedido) {
        if (!isEnabled()) {
            return;
        }
        for (ExpenseCardListener escuchador : escuchadoresTarjeta) {
            escuchador.onSettleToggled(expenseId, estadoPedido);
        }
    }

    /**
     * Avisa de que se quiere editar el gasto.
     */
    protected void avisarPeticionEditar() {
        if (!isEnabled()) {
            return;
        }
        for (ExpenseCardListener escuchador : escuchadoresTarjeta) {
            escuchador.onEditRequested(expenseId);
        }
    }

    /**
     * Avisa de que se quiere eliminar el gasto.
     */
    protected void avisarPeticionEliminar() {
        if (!isEnabled()) {
            return;
        }
        for (ExpenseCardListener escuchador : escuchadoresTarjeta) {
            escuchador.onDeleteRequested(expenseId);
        }
    }

    // ---------- Avisos de cambio (patrón JavaBean) ----------

    /**
     * Apunta un escuchador de cambios de propiedad.
     *
     * @param listener el escuchador
     */
    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        super.addPropertyChangeListener(listener);
        if (propertySupport != null) {
            propertySupport.addPropertyChangeListener(listener);
        }
    }

    /**
     * Quita un escuchador de cambios de propiedad.
     *
     * @param listener el escuchador
     */
    @Override
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        super.removePropertyChangeListener(listener);
        if (propertySupport != null) {
            propertySupport.removePropertyChangeListener(listener);
        }
    }

    /**
     * Apunta un escuchador para una sola propiedad.
     *
     * @param propertyName nombre de la propiedad, por ejemplo {@link #PROP_AMOUNT}
     * @param listener     el escuchador
     */
    @Override
    public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        super.addPropertyChangeListener(propertyName, listener);
        if (propertySupport != null) {
            propertySupport.addPropertyChangeListener(propertyName, listener);
        }
    }

    /**
     * Quita un escuchador de una sola propiedad.
     *
     * @param propertyName nombre de la propiedad
     * @param listener     el escuchador
     */
    @Override
    public void removePropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        super.removePropertyChangeListener(propertyName, listener);
        if (propertySupport != null) {
            propertySupport.removePropertyChangeListener(propertyName, listener);
        }
    }

    // ---------- Pintado ----------

    /**
     * Pinta el fondo y el borde redondeados según el estado.
     *
     * @param g el contexto gráfico
     */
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
            return; // la tarjeta todavía se está construyendo
        }
        NumberFormat euros = NumberFormat.getCurrencyInstance(new Locale("es", "ES"));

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

        // Orden de prioridad: deshabilitado, seleccionado, hover, saldado, normal
        if (!isEnabled()) {
            colorFondo = FONDO_DESHABILITADO;
            colorBorde = BORDE_NORMAL;
            grosorBorde = 1;
        } else if (selected) {
            colorFondo = FONDO_SELECCION;
            colorBorde = BORDE_SELECCION;
            grosorBorde = 2;
        } else if (hover) {
            if (ratonPulsado) {
                colorFondo = FONDO_HOVER.darker();
            } else {
                colorFondo = FONDO_HOVER;
            }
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
        // T-3.3: con el foco del teclado el borde se ve más gordo
        if (isEnabled() && !selected && isFocusOwner()) {
            colorBorde = accentColor;
            grosorBorde = 2;
        }

        getAccessibleContext().setAccessibleName(title + ", " + euros.format(amount)
                + ", " + lblEstado.getText().toLowerCase() + ", pagado por " + payerName);
        repaint();
    }

    // ---------- Métodos de ayuda ----------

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
        switch (c) {
            case "COMIDA", "TRANSPORTE", "CASA", "OCIO":
                return c;
            default:
                return "GENERAL";
        }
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
                // Si no se puede cargar, Java usa una fuente parecida por defecto
            }
        }
    }

    // ---------- Icono de categoría dibujado por código ----------

    /**
     * Icono redondo con las dos primeras letras de la categoría.
     * Se dibuja con código, así que no necesita archivos de imagen.
     */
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