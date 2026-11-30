package page.graphics;

/**
 * Snapshot of PPI data drawn by the layers.
 * Fields stay stubbed until geometry is verified; callers replace the whole state via
 * {@link GraphicsView#setScene(GraphicsSceneState)}.
 */
public class GraphicsSceneState {

    public GraphicsSceneState() {
    }

    /** Shallow copy for replace-on-set. */
    public GraphicsSceneState copy() {
        return new GraphicsSceneState();
    }
}
