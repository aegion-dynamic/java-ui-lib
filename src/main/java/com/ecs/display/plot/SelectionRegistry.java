package com.ecs.display.plot;

import java.util.ArrayList;
import java.util.List;

/**
 * Central hit-test and selection store for objects drawn by the layers.
 * {@link #rebuild(List)} replaces the pick list; {@link #selectAt(int, int)}
 * walks topmost-first (last in the list wins when lists are built bottom-up).
 */
public class SelectionRegistry {

    private final List<Selectable> targets = new ArrayList<Selectable>();
    private final List<SelectionListener> listeners = new ArrayList<SelectionListener>();
    private Selectable selected;

    /** Replace the current hit-test list. Does not change the selection. */
    public void rebuild(List<Selectable> next) {
        targets.clear();
        if (next != null) {
            targets.addAll(next);
        }
    }

    /**
     * Pick the topmost selectable under (x, y).
     * Returns true when the selection changed.
     */
    public boolean selectAt(int x, int y) {
        Selectable hit = null;
        for (int i = targets.size() - 1; i >= 0; i--) {
            Selectable candidate = targets.get(i);
            if (candidate != null && candidate.contains(x, y)) {
                hit = candidate;
                break;
            }
        }
        return apply(hit);
    }

    /** Clear the current selection. Returns true when something was selected. */
    public boolean clearSelection() {
        return apply(null);
    }

    /** The current selection, or null. */
    public Selectable getSelected() {
        return selected;
    }

    public void addSelectionListener(SelectionListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeSelectionListener(SelectionListener listener) {
        listeners.remove(listener);
    }

    private boolean apply(Selectable next) {
        if (selected == next) {
            return false;
        }
        if (selected != null && next != null && selected.getId() != null
                && selected.getId().equals(next.getId())) {
            selected = next;
            return false;
        }
        selected = next;
        for (int i = 0; i < listeners.size(); i++) {
            listeners.get(i).selectionChanged(selected);
        }
        return true;
    }
}
