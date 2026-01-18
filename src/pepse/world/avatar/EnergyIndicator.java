package pepse.world.avatar;

import danogl.GameObject;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;

/**
 * A simple gameobject that indicates the current energy of the character. uses a simple text renderer
 */
public class EnergyIndicator extends GameObject {
    private final TextRenderable textRenderer;
    /**
     * Construct a new EnergyIndicator instance.
     *
     * @param topLeftCorner Position of the object, in window coordinates (pixels).
     *                      Note that (0,0) is the top-left corner of the window.
     */
    public EnergyIndicator(Vector2 topLeftCorner) {
        super(topLeftCorner, new Vector2(300, 30), null);
        this.textRenderer = new TextRenderable("");
        renderer().setRenderable(textRenderer);
    }

    /**
     * Updates the energy shown
     * @param newEnergy the energy value to be shown
     */
    public void updateEnergy(int newEnergy) {
        textRenderer.setString(String.valueOf(newEnergy));
    }
}
