package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;
import pepse.world.Terrain;
//import danogl.components.Component;

import java.awt.*;

public class SunHalo {

    public static GameObject create(GameObject sun){
        Color sunHaloColor = new Color(255, 255, 0, 20);
        OvalRenderable circle= new OvalRenderable(sunHaloColor);
        Vector2 dimension= new Vector2(sun.getDimensions().x()*2, sun.getDimensions().y()*2);
        GameObject sunHalo= new GameObject(sun.getCenter(), dimension, circle);
        sunHalo.setCenter(sun.getCenter());

        sunHalo.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);

        //make the halo move with the sun
        sunHalo.addComponent(deltaTime->sunHalo.setCenter(sun.getCenter()));

        sun.setTag("sun");
        sunHalo.setTag("sunHalo");

        return sunHalo;
    }
}

