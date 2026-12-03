package com.ecs.display.plot;

/**
 * A hit-testable object contributed by a layer.
 */
public interface Selectable {

    /** Stable id within the scene. */
    String getId();

    /** Layer that owns this object. */
    String getLayerId();

    /** True when the point in view coordinates hits this object. */
    boolean contains(int x, int y);

    /** Optional payload for callers; may be null. */
    Object getPayload();
}
