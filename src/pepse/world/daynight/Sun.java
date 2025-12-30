package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;
import pepse.world.Terrain;
import java.awt.*;

/**
 * Represents the Sun object in the game world.
 * The sun functions as a visual indicator of the day-night cycle, moving in a circular path
 * across the sky based on a defined cycle length.
 *
 * @author Shelly Revivo and Itamar Rahamim
 */
public class Sun {
    private static final int SIZE=90;

    /**
     * Creates a new GameObject representing the sun.
     * The sun is initialized at a specific position in the sky and configured to rotate
     * cyclically around a central point to simulate the passage of time.
     *
     * @param windowDimensions The dimensions of the game window.
     * @param cycleLength The time (in seconds) it takes for the sun to complete one full cycle (360 degrees).
     * @return The created Sun GameObject.
     */
    public static GameObject create(Vector2 windowDimensions, float cycleLength) {
        float x= windowDimensions.x()/2-(SIZE/2);
        float y= Terrain.getGroundHeightAt0() /2;
        Vector2 position = new Vector2(x, y);
        Vector2 dimensions = new Vector2(SIZE,SIZE);
        OvalRenderable circle= new OvalRenderable(Color.YELLOW);
        GameObject sun= new GameObject(position, dimensions, circle);

        // Ensure the sun moves with the camera (UI layer) so it stays visible
        sun.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        Vector2 cycleCenter= new Vector2(windowDimensions.x()/2, Terrain.getGroundHeightAt0());

        // Create a transition for the circular movement.
        // The lambda calculates the new center by rotating the initial vector around the cycle center.
        new Transition<Float>(
                sun,
                (Float angle) -> sun.setCenter
                (position.subtract(cycleCenter)
                        .rotated(angle)
                        .add(cycleCenter))
                ,
                0f,
                360f,
                Transition.LINEAR_INTERPOLATOR_FLOAT,
                cycleLength,
                Transition.TransitionType.TRANSITION_LOOP,
                null);
        sun.setTag("sun");

        return sun;
    }


}
