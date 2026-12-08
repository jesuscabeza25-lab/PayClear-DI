import com.formdev.flatlaf.FlatLightLaf;
import com.payclear.ui.components.ExpenseCardPanel;
import com.payclear.ui.events.ExpenseCardListener;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class ExpenseCardTestHarness {

    private static final List<ExpenseCardPanel> tarjetas = new ArrayList<>();
    private static final JTextArea areaEventos = new JTextArea(6, 40);
    private static JPanel panelTarjetas;

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> {
            panelTarjetas = new JPanel(new GridLayout(0, 1, 0, 10));
            panelTarjetas.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

            tarjetas.add(new ExpenseCardPanel()); // valores por defecto (CA-01)
            tarjetas.add(new ExpenseCardPanel("g1", "Cena Supermercado Mercadona", 48.5, "Jesús", "22/11/2026", false));

            ExpenseCardPanel saldada = new ExpenseCardPanel("g2", "Gasolina viaje", 60, "Guillermo", "20/11/2026", true);
            saldada.setCategory("TRANSPORTE");
            tarjetas.add(saldada);

            ExpenseCardPanel seleccionada = new ExpenseCardPanel("g3", "Luz noviembre", 75.2, "José Luis", "18/11/2026", false);
            seleccionada.setSelected(true);
            tarjetas.add(seleccionada);

            ExpenseCardPanel bloqueada = new ExpenseCardPanel("g4", "Importe negativo", -12, "Sofía", "17/11/2026", false);
            bloqueada.setEnabled(false); // CA-03 (0,00 €) y CA-06
            tarjetas.add(bloqueada);

            // T-3.3: esta ventana hace de controladorDePrueba. Escucha las tarjetas,
            // escribe cada evento abajo y decide qué hacer con él
            ExpenseCardListener controladorDePrueba = new ExpenseCardListener() {
                @Override
                public void onCardSelected(String expenseId) {
                    escribirEvento("onCardSelected(" + expenseId + ")");
                    for (ExpenseCardPanel tarjeta : tarjetas) {
                        tarjeta.setSelected(tarjeta.getExpenseId().equals(expenseId));
                    }
                }

                @Override
                public void onSettleToggled(String expenseId, boolean newSettledState) {
                    escribirEvento("onSettleToggled(" + expenseId + ", " + newSettledState + ")");
                    ExpenseCardPanel tarjeta = buscarTarjeta(expenseId);
                    if (tarjeta != null) {
                        tarjeta.setSettled(newSettledState);
                    }
                }

                @Override
                public void onEditRequested(String expenseId) {
                    escribirEvento("onEditRequested(" + expenseId + ")");
                }

                @Override
                public void onDeleteRequested(String expenseId) {
                    escribirEvento("onDeleteRequested(" + expenseId + ")");
                    ExpenseCardPanel tarjeta = buscarTarjeta(expenseId);
                    if (tarjeta != null) {
                        tarjetas.remove(tarjeta);
                        panelTarjetas.remove(tarjeta);
                        panelTarjetas.revalidate();
                        panelTarjetas.repaint();
                    }
                }
            };

            for (ExpenseCardPanel tarjeta : tarjetas) {
                tarjeta.addExpenseCardListener(controladorDePrueba);
                panelTarjetas.add(tarjeta);
            }

            areaEventos.setEditable(false);
            areaEventos.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            JScrollPane panelEventos = new JScrollPane(areaEventos);
            panelEventos.setBorder(BorderFactory.createTitledBorder("Eventos recibidos (ExpenseCardListener)"));

            JFrame ventana = new JFrame("Prueba ExpenseCardPanel");
            ventana.add(panelTarjetas, BorderLayout.CENTER);
            ventana.add(panelEventos, BorderLayout.SOUTH);
            ventana.pack();
            ventana.setLocationRelativeTo(null);
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setVisible(true);
        });
    }

    private static ExpenseCardPanel buscarTarjeta(String expenseId) {
        for (ExpenseCardPanel tarjeta : tarjetas) {
            if (tarjeta.getExpenseId().equals(expenseId)) {
                return tarjeta;
            }
        }
        return null;
    }

    private static void escribirEvento(String evento) {
        areaEventos.append(evento + "\n");
    }
}