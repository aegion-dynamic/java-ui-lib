package com.ecs.display.tracktree;

import java.util.EventListener;

/**
 * Tells the system what the operator did on a {@link TrackTreePanel}.
 * Every call runs on the Swing event thread.
 * Extend {@link TrackTreeAdapter} to implement only the calls you need.
 */
public interface TrackTreeListener extends EventListener {

    /** A track row was selected, by mouse or keyboard. */
    void trackSelected(TrackTreeEvent event);

    /**
     * The selected track is no longer selected: the operator ctrl-clicked it,
     * {@link TrackTreePanel#clearSelection()} was called, or a list update removed it.
     */
    void selectionCleared(TrackTreeEvent event);

    /** A type row (UNKNOWN, AIR, ...) was clicked open or closed. */
    void typeToggled(TrackTreeEvent event);
}
