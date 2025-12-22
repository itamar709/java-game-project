package pepse.world;

import danogl.GameObject;
import danogl.components.GameObjectPhysics;
import danogl.components.Transition;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.awt.*;
import java.util.Random;

public class Block extends GameObject {
    public static final int SIZE = 30;
    public static final Color SKY_COLOR = Color.decode("#80C6E5");

    public Block(Vector2 topLeftCorner, Renderable renderable) {
        super(topLeftCorner, Vector2.ONES.mult(SIZE), renderable);
        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        physics().setMass(GameObjectPhysics.IMMOVABLE_MASS);
    }


    public void transitionAngle() {
        Transition<Float> transition = new Transition<Float>(
                this,
                this.renderer()::setRenderableAngle,
                -10f,
                10f,
                Transition.LINEAR_INTERPOLATOR_FLOAT,
                3,
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                null);
    }

    public void transitionSize() {
        Random random = new Random();
        new Transition<Vector2>(
                this,
                this::setDimensions,
                new Vector2(Block.SIZE, Block.SIZE),
                new Vector2(Block.SIZE - 2, Block.SIZE - 2),
                Transition.LINEAR_INTERPOLATOR_VECTOR,
                (float)(1 + random.nextFloat()),
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                null);
    }

}
