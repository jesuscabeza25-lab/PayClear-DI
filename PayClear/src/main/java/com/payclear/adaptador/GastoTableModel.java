package com.payclear.adaptador;

import com.payclear.modelo.Gasto;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * @author Equipo PayClear
 */
public class GastoTableModel extends AbstractTableModel {

    private final String[] columnas = {"Concepto", "Pagador", "Importe", "Fecha"};
    private List<Gasto> gastos = new ArrayList<>();

    public void setGastos(List<Gasto> nuevosGastos) {
        this.gastos = nuevosGastos != null ? new ArrayList<>(nuevosGastos) : new ArrayList<>();
        fireTableDataChanged();
    }

    public Gasto getGastoEnFila(int fila) {
        return gastos.get(fila);
    }

    @Override
    public int getRowCount() {
        return gastos.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnas[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Gasto gasto = gastos.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> gasto.getConcepto();
            case 1 -> gasto.getPagador();
            case 2 -> String.format("%.2f €", gasto.getImporte());
            case 3 -> gasto.getFecha() != null ? gasto.getFecha().toString() : "";
            default -> "";
        };
    }
}
