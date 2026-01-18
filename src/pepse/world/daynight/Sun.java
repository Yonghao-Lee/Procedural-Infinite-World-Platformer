package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.OvalRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.awt.*;

/**
 * A utility class with the create() method that creates a new sun, a game object that revolves in a
 * circle
 * Author : Omer Cohen
 */
public class Sun {
    public static final int SUN_SIZE = 50;
    public static final int CYCLE_RADIUS = 300;

    /**
     * creates the sun game object. A yellow circle that goes around in a cycleLength length of time.
     * @param windowDimensions vector2 that describes the dimension of the game window
     * @param cycleLength the amount of time the sun takes to complete a full rotation
     * @return the newly created sun object
     */
    public static GameObject create(Vector2 windowDimensions, float cycleLength){
        Renderable sunRenderable = new OvalRenderable(Color.YELLOW);
        Vector2 cycleCenter = new  Vector2(windowDimensions.x()/2, windowDimensions.y() / 2);
        Vector2 initialSunCenter = cycleCenter.add(new Vector2(0, -CYCLE_RADIUS));
        GameObject sun = new GameObject(initialSunCenter, Vector2.ONES.mult(SUN_SIZE),
                sunRenderable);
        sun.setTag("sun");
        sun.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);

        // create the transition
        new Transition<>(sun,
                (Float angle) -> sun.setCenter(
                        (initialSunCenter.subtract(cycleCenter).rotated(angle).add(cycleCenter))),
                0f, 360f,
                Transition.LINEAR_INTERPOLATOR_FLOAT,
                cycleLength,
                Transition.TransitionType.TRANSITION_LOOP,
                null
                );

        return sun;
    }
}
