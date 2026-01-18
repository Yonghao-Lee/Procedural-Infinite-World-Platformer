package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;

import java.awt.*;

/**
 * Responsible for creating a visual halo effect around the sun.
 * The halo is a semi-transparent circle that follows the sun's position every frame.
 */
public class SunHalo {
    private static final String HALO_TAG = "sunHalo";
    private static final float HALO_SIZE_MULTIPLIER = 1.5f;
    private static final Color HALO_COLOR = new Color(255, 255, 0, 20);
    /**
     * Creates a halo GameObject that tracks a target sun object.
     * @param sun The sun GameObject that this halo should follow.
     * @return A GameObject representing the sun's halo.
     */
    public static GameObject create(GameObject sun) {
        Vector2 haloSize = sun.getDimensions().mult(HALO_SIZE_MULTIPLIER);
        GameObject sunHalo = new GameObject(
                Vector2.ZERO,
                haloSize,
                new OvalRenderable(HALO_COLOR)
        );

        sunHalo.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        sunHalo.setTag(HALO_TAG);

        sunHalo.addComponent(deltaTime -> sunHalo.setCenter(sun.getCenter()));
        return sunHalo;
    }
}
