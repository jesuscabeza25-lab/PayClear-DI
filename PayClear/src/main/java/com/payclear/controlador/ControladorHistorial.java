package com.payclear.controlador;

import VistaPrincipal.VistaHistorial;
import com.payclear.modelo.Expense;
import com.payclear.ui.events.ExpenseCardListener;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Equipo PayClear
 */
public class ControladorHistorial implements ExpenseCardListener {

    private final VistaHistorial vista;
    private final List<Expense> gastos;

    public ControladorHistorial(VistaHistorial vista) {
        this.vista = vista;
        this.gastos = new ArrayList<>();
    }

    public void iniciar() {
        gastos.add(new Expense("g1", "Cena en restaurante", 50.0, "Guillermo", "22/11/2026", "COMIDA", false));
        gastos.add(new Expense("g2", "Compra compartida de piso", 40.0, "José Luis", "20/11/2026", "CASA", false));
        gastos.add(new Expense("g3", "Transporte / Taxi puntual", 20.0, "Jesús", "18/11/2026", "TRANSPORTE", false));
        vista.mostrarGastos(gastos);
        vista.actualizarResumen(gastos.size(), contarPendientes());
    }

    @Override
    public void onCardSelected(String expenseId) {
        vista.marcarSeleccionada(expenseId);
    }

    @Override
    public void onSettleToggled(String expenseId, boolean newSettledState) {
        Expense gasto = buscarGasto(expenseId);
        if (gasto == null) {
            return;
        }
        gasto.setSettled(newSettledState);
        vista.cambiarSaldado(expenseId, newSettledState);
        vista.actualizarResumen(gastos.size(), contarPendientes());
    }

    @Override
    public void onEditRequested(String expenseId) {
        Expense gasto = buscarGasto(expenseId);
        if (gasto == null) {
            return;
        }
        String nuevoConcepto = vista.pedirNuevoConcepto(gasto.getTitle());
        if (nuevoConcepto == null || nuevoConcepto.isBlank()) {
            return;
        }
        gasto.setTitle(nuevoConcepto.trim());
        vista.cambiarConcepto(expenseId, gasto.getTitle());
    }

    @Override
    public void onDeleteRequested(String expenseId) {
        Expense gasto = buscarGasto(expenseId);
        if (gasto == null) {
            return;
        }
        if (vista.confirmarEliminar(gasto.getTitle())) {
            gastos.remove(gasto);
            vista.mostrarGastos(gastos);
            vista.actualizarResumen(gastos.size(), contarPendientes());
        }
    }

    private Expense buscarGasto(String expenseId) {
        for (Expense gasto : gastos) {
            if (gasto.getId().equals(expenseId)) {
                return gasto;
            }
        }
        return null;
    }

    private int contarPendientes() {
        int pendientes = 0;
        for (Expense gasto : gastos) {
            if (!gasto.isSettled()) {
                pendientes++;
            }
        }
        return pendientes;
    }
}
