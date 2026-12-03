package com.ecs.display.plot;

/**
 * Notified when the PPI selection changes.
 */
public interface SelectionListener {

    /**
     * Called after a selection change.
     * {@code selected} is null when the selection was cleared.
     */
    void selectionChanged(Selectable selected);
}
