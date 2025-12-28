package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;
import pepse.world.Terrain;
//import danogl.components.Component;

import java.awt.*;

/**
 * Represents the halo effect surrounding the sun.
 * The halo is a semi-transparent circle that follows the sun's movement to create a glowing effect.
 *
 * @author Shelly and Itamar
 */
public class SunHalo {

    /**
     * Creates a new GameObject representing the sun's halo.
     * The halo is created with a specific transparency and size relative to the sun.
     * It allows includes a component that ensures it constantly follows the sun's center.
     *
     * @param sun The sun GameObject that this halo should surround and follow.
     * @return The created SunHalo GameObject.
     */
    public static GameObject create(GameObject sun){
        // Define a yellow color with low opacity (alpha = 20) for the halo effect
        Color sunHaloColor = new Color(255, 255, 0, 20);
        OvalRenderable circle= new OvalRenderable(sunHaloColor);

        // The halo is defined to be larger than the sun (2x dimensions)
        Vector2 dimension= new Vector2(sun.getDimensions().x()*2, sun.getDimensions().y()*2);
        GameObject sunHalo= new GameObject(sun.getCenter(), dimension, circle);
        sunHalo.setCenter(sun.getCenter());

        sunHalo.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);

        // Add a component to update the halo's position every frame to match the sun's center
        sunHalo.addComponent(deltaTime->sunHalo.setCenter(sun.getCenter()));

        sun.setTag("sun");

        // Tagging for identification
        sunHalo.setTag("sunHalo");

        return sunHalo;
    }
}

