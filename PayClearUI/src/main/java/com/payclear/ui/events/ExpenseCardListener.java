package com.payclear.ui.events;

import java.util.EventListener;

/**
 * Escuchador para las acciones del usuario sobre una tarjeta de gasto.
 *
 * @author Equipo PayClear
 */
public interface ExpenseCardListener extends EventListener {

    void onCardSelected(String expenseId);

    void onSettleToggled(String expenseId, boolean newSettledState);

    void onEditRequested(String expenseId);

    void onDeleteRequested(String expenseId);
}
