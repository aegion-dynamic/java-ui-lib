package page.graphics;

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
