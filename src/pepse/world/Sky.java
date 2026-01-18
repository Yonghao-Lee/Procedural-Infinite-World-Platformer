package pepse.world;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;

import java.awt.*;

/**
 * utility class that handles the creation of the sky, which is a simple rectangular rectangle that fills
 * the screen.
 * Author : Omer Cohen
 */
public class Sky {
    private static final Color BASIC_SKY_COLOR = Color.decode("#80C6E5");
    public static final String SKY_TAG = "sky";

    /**
     * the center function, create the sky object and returns it.
     * @param windowDimensions A vector 2 that holds the x and y dimensions of the screen, will dictate the
     *                        size of the sky itself.
     * @return A game object of the sky.
     */
    public static GameObject create(Vector2 windowDimensions){
        GameObject sky = new GameObject(
                Vector2.ZERO, windowDimensions, new RectangleRenderable(BASIC_SKY_COLOR));
        sky.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        sky.setTag(SKY_TAG);
        return sky;
    }
}
