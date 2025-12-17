package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;
import pepse.world.Terrain;

import java.awt.*;

public class Sun {
    private static final int SIZE=90;

    public static GameObject create(Vector2 windowDimentions, float cycleLength) {
        float x= windowDimentions.x()/2-(SIZE/2);
        float y= Terrain.getGroundHeightAt0() /2;
        Vector2 position = new Vector2(x, y);
        Vector2 dimensions = new Vector2(SIZE,SIZE);
        OvalRenderable circle= new OvalRenderable(Color.YELLOW);
        GameObject sun= new GameObject(position, dimensions, circle);
        sun.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        Vector2 cycleCenter= new Vector2(windowDimentions.x()/2, Terrain.getGroundHeightAt0());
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
