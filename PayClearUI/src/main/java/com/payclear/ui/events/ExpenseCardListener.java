package com.payclear.ui.events;

import java.util.EventListener;

/**
 * Escuchador de las acciones del usuario sobre una tarjeta de gasto.
 * La tarjeta solo avisa; qué se hace después lo decide el controlador.
 *
 * @author Equipo PayClear
 * @version 1.0
 */
public interface ExpenseCardListener extends EventListener {

    /**
     * Se llama al pulsar la tarjeta.
     *
     * @param expenseId id del gasto pulsado
     */
    void onCardSelected(String expenseId);

    /**
     * Se llama al pulsar el botón de saldar o deshacer.
     *
     * @param expenseId        id del gasto
     * @param newSettledState  estado que pide el usuario: {@code true} saldado,
     *                         {@code false} pendiente
     */
    void onSettleToggled(String expenseId, boolean newSettledState);

    /**
     * Se llama al pulsar el botón de editar.
     *
     * @param expenseId id del gasto
     */
    void onEditRequested(String expenseId);

    /**
     * Se llama al pulsar el botón de eliminar.
     *
     * @param expenseId id del gasto
     */
    void onDeleteRequested(String expenseId);
}