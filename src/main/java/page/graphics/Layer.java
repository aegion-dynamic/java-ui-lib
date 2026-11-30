package page.graphics;

import java.awt.Graphics2D;
import java.util.List;

/**
 * One drawable plane in the PPI stack.
 * Visibility is decided outside this type by {@link LayerVisibility}.
 */
public interface Layer {

    /** Stable id used by {@link LayerVisibility} and {@link Selectable}. */
    String getId();

    /** Draw this layer into the view. */
    void paint(Graphics2D g, int width, int height, GraphicsSceneState scene);

    /** Append hit-testable objects for the current scene into {@code out}. */
    void collectSelectables(List<Selectable> out, GraphicsSceneState scene);
}
