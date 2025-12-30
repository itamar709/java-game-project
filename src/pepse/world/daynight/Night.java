package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;
import java.awt.*;

/**
 * Responsible for creating the night effect in the game.
 * The night is represented by a black rectangular overlay that covers the entire screen.
 * The opacity of this overlay changes cyclically to simulate the transition between day and night.
 *
 * @author Shelly Revivo and Itamar Rahamim
 */
public class Night {

    private static final Float MIDNIGHT_OPACITY = 0.5f;

    /**
     * Creates a GameObject representing the night.
     * The object is a black rectangle with a transition that changes its opacity
     * from 0 (day) to a maximum darkness (midnight) and back.
     *
     * @param windowDimensions The dimensions of the game window, used to size the overlay.
     * @param cycleLength      The duration (in seconds) of half a day cycle (e.g., day to night).
     * @return A new GameObject representing the night overlay.
     */
    public static GameObject create(Vector2 windowDimensions, float cycleLength){
        GameObject night= new GameObject(
                Vector2.ZERO,
                windowDimensions,
                new RectangleRenderable(Color.BLACK)
        );
        night.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        night.setTag("night");

        // Creates a transition that interpolates the opacity from 0 to 0.5 and back,
        // simulating the gradual darkening and brightening of the sky.
        new Transition<Float>(
                night,
                night.renderer()::setOpaqueness,
                0f,
                MIDNIGHT_OPACITY,
                Transition.CUBIC_INTERPOLATOR_FLOAT,
                cycleLength,
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                null
        );
        return night;
    }
}
