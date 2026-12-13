
package com.payclear.ui.components;

/**
 *
 * @author Equipo PayClear
 */

import com.payclear.ui.events.ExpenseCardListener;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ExpenseCardPanelTest {

    @Test
    public void testValoresPorDefecto() {
        ExpenseCardPanel tarjeta = new ExpenseCardPanel();
        assertEquals("", tarjeta.getExpenseId());
        assertEquals("Nuevo gasto", tarjeta.getTitle());
        assertEquals(0.0, tarjeta.getAmount(), 0.0001);
        assertEquals("Sin asignar", tarjeta.getPayerName());
        assertEquals("--/--/----", tarjeta.getDateText());
        assertEquals("GENERAL", tarjeta.getCategory());
        assertFalse(tarjeta.isSettled());
        assertFalse(tarjeta.isSelected());
        assertTrue(tarjeta.isEnabled());
        assertTrue(tarjeta.isFocusable());
    }

    @Test
    public void testValidacionLimitesYValoresNulos() {
        ExpenseCardPanel tarjeta = new ExpenseCardPanel();
        Color colorInicial = tarjeta.getAccentColor();

        tarjeta.setExpenseId(null);
        tarjeta.setTitle("   ");
        tarjeta.setPayerName(null);
        tarjeta.setDateText("");
        tarjeta.setAmount(-25.50);
        tarjeta.setCategory("DESCONOCIDA");
        tarjeta.setAccentColor(null);

        assertEquals("", tarjeta.getExpenseId());
        assertEquals("Nuevo gasto", tarjeta.getTitle());
        assertEquals("Sin asignar", tarjeta.getPayerName());
        assertEquals("--/--/----", tarjeta.getDateText());
        assertEquals(0.0, tarjeta.getAmount(), 0.0001);
        assertEquals("GENERAL", tarjeta.getCategory());
        assertEquals(colorInicial, tarjeta.getAccentColor());

        tarjeta.setAmount(Double.NaN);
        assertEquals(0.0, tarjeta.getAmount(), 0.0001);

        tarjeta.setAmount(Double.POSITIVE_INFINITY);
        assertEquals(0.0, tarjeta.getAmount(), 0.0001);
    }

    @Test
    public void testPropiedadesLigadasDisparanPropertyChange() {
        ExpenseCardPanel tarjeta = new ExpenseCardPanel();
        AtomicReference<PropertyChangeEvent> eventoMonto = new AtomicReference<>();
        AtomicReference<PropertyChangeEvent> eventoSaldado = new AtomicReference<>();

        tarjeta.addPropertyChangeListener(ExpenseCardPanel.PROP_AMOUNT, eventoMonto::set);
        tarjeta.addPropertyChangeListener(ExpenseCardPanel.PROP_SETTLED, eventoSaldado::set);

        tarjeta.setAmount(42.75);
        tarjeta.setSettled(true);

        assertNotNull(eventoMonto.get());
        assertEquals(0.0, (Double) eventoMonto.get().getOldValue(), 0.0001);
        assertEquals(42.75, (Double) eventoMonto.get().getNewValue(), 0.0001);

        assertNotNull(eventoSaldado.get());
        assertEquals(false, eventoSaldado.get().getOldValue());
        assertEquals(true, eventoSaldado.get().getNewValue());
    }

    @Test
    public void testClicTarjetaDisparaOnCardSelectedEnEDT() throws Exception {
        AtomicReference<String> idRecibido = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            ExpenseCardPanel tarjeta = new ExpenseCardPanel("g-10", "Cena", 30.0, "Ana", "29/11/2026", false);
            tarjeta.addExpenseCardListener(new ExpenseCardListener() {
                @Override
                public void onCardSelected(String expenseId) {
                    idRecibido.set(expenseId);
                }

                @Override
                public void onSettleToggled(String expenseId, boolean newSettledState) {
                }

                @Override
                public void onEditRequested(String expenseId) {
                }

                @Override
                public void onDeleteRequested(String expenseId) {
                }
            });

            MouseEvent clic = new MouseEvent(
                    tarjeta,
                    MouseEvent.MOUSE_CLICKED,
                    System.currentTimeMillis(),
                    0,
                    10,
                    10,
                    1,
                    false,
                    MouseEvent.BUTTON1
            );
            tarjeta.dispatchEvent(clic);
        });

        assertEquals("g-10", idRecibido.get());
    }

    @Test
    public void testBotonesInternosDisparanEventosEnEDT() throws Exception {
        AtomicReference<String> idSaldar = new AtomicReference<>();
        AtomicBoolean estadoSaldar = new AtomicBoolean(false);
        AtomicReference<String> idEditar = new AtomicReference<>();
        AtomicReference<String> idEliminar = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            ExpenseCardPanel tarjeta = new ExpenseCardPanel("g-20", "Gasolina", 50.0, "Luis", "29/11/2026", false);
            tarjeta.addExpenseCardListener(new ExpenseCardListener() {
                @Override
                public void onCardSelected(String expenseId) {
                }

                @Override
                public void onSettleToggled(String expenseId, boolean newSettledState) {
                    idSaldar.set(expenseId);
                    estadoSaldar.set(newSettledState);
                }

                @Override
                public void onEditRequested(String expenseId) {
                    idEditar.set(expenseId);
                }

                @Override
                public void onDeleteRequested(String expenseId) {
                    idEliminar.set(expenseId);
                }
            });

            JButton btnSaldar = buscarBoton(tarjeta, "Saldar");
            JButton btnEditar = buscarBoton(tarjeta, "Editar");
            JButton btnEliminar = buscarBoton(tarjeta, "Eliminar");

            assertNotNull(btnSaldar);
            assertNotNull(btnEditar);
            assertNotNull(btnEliminar);

            btnSaldar.doClick();
            btnEditar.doClick();
            btnEliminar.doClick();
        });

        assertEquals("g-20", idSaldar.get());
        assertTrue(estadoSaldar.get());
        assertEquals("g-20", idEditar.get());
        assertEquals("g-20", idEliminar.get());
    }

    @Test
    public void testTarjetaDeshabilitadaBloqueaBotones() throws Exception {
        AtomicBoolean eventoDisparado = new AtomicBoolean(false);

        SwingUtilities.invokeAndWait(() -> {
            ExpenseCardPanel tarjeta = new ExpenseCardPanel("g-30", "Luz", 80.0, "Carlos", "29/11/2026", false);
            tarjeta.addExpenseCardListener(new ExpenseCardListener() {
                @Override
                public void onCardSelected(String expenseId) {
                    eventoDisparado.set(true);
                }

                @Override
                public void onSettleToggled(String expenseId, boolean newSettledState) {
                    eventoDisparado.set(true);
                }

                @Override
                public void onEditRequested(String expenseId) {
                    eventoDisparado.set(true);
                }

                @Override
                public void onDeleteRequested(String expenseId) {
                    eventoDisparado.set(true);
                }
            });

            tarjeta.setEnabled(false);

            JButton btnSaldar = buscarBoton(tarjeta, "Saldar");
            JButton btnEditar = buscarBoton(tarjeta, "Editar");
            JButton btnEliminar = buscarBoton(tarjeta, "Eliminar");

            assertFalse(btnSaldar.isEnabled());
            assertFalse(btnEditar.isEnabled());
            assertFalse(btnEliminar.isEnabled());

            btnSaldar.doClick();
            btnEditar.doClick();
            btnEliminar.doClick();
        });

        assertFalse(eventoDisparado.get());
    }

    private JButton buscarBoton(Container contenedor, String texto) {
        for (Component c : contenedor.getComponents()) {
            if (c instanceof JButton) {
                JButton b = (JButton) c;
                if (texto.equals(b.getText())) {
                    return b;
                }
            } else if (c instanceof Container) {
                JButton encontrado = buscarBoton((Container) c, texto);
                if (encontrado != null) {
                    return encontrado;
                }
            }
        }
        return null;
    }
}