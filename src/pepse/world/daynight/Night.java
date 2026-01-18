package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;
import java.awt.Color;
/**
 * Handles the creation of the night effect (darkness overlay).
 * The darkness intensity changes over time to simulate a day-night cycle.
 */
public class Night {
    private static final Float MIDNIGHT_OPACITY = 0.5f;
    /**
     * Creates a black overlay that changes opacity to simulate night.
     * @param windowDimensions Dimensions of the window to cover.
     * @param cycleLength Total time (seconds) for a full day-night cycle.
     * @return The night GameObject.
     */
    public static GameObject create(Vector2 windowDimensions, float cycleLength) {
        GameObject night = new GameObject(
                Vector2.ZERO, windowDimensions,
                new RectangleRenderable(Color.BLACK));

        night.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        night.setTag("night");

        // Creating the transition
        new Transition<Float>(
                night,
                night.renderer()::setOpaqueness,
                0f,
                MIDNIGHT_OPACITY,
                Transition.CUBIC_INTERPOLATOR_FLOAT,
                cycleLength / 2,
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                null
        );

        return night;
    }
}
