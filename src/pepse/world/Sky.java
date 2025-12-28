package pepse.world;

import danogl.GameManager;
import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;

import java.awt.*;

/**
 * Represents the sky in the game world.
 * The sky is a background object that covers the entire screen and follows the camera.
 *
 * @author Shelly and Itamar
 */
public class Sky {

    private static final Color BASIC_SKY_COLOR = Color.decode("#80C6E5");

    /**
     * Creates a new GameObject representing the sky.
     * The sky is a solid colored rectangle that spans the dimensions of the window.
     * It is set to camera coordinates so that it remains static relative to the view
     * even when the camera moves.
     *
     * @param windowDimensions The dimensions of the game window.
     * @return The created Sky GameObject.
     */
    public static GameObject create(Vector2 windowDimensions){
        GameObject sky= new GameObject(
                Vector2.ZERO,
                windowDimensions,
                new RectangleRenderable(BASIC_SKY_COLOR)
        );
        sky.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        sky.setTag("sky");
        return sky;

    }
}
