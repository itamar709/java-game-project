package pepse.world;

import danogl.GameObject;
import danogl.components.GameObjectPhysics;
import danogl.components.Transition;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import java.awt.*;
import java.util.Random;

/**
 * Represents a single block in the game world.
 * Blocks are fixed-size rectangular objects that serve as the building units for the terrain
 * and other structures (like tree trunks and leaves).
 * They are defined as immovable physical objects.
 * @author Shelly Revivo and Itamar Rahamim
 */
public class Block extends GameObject {
    /**
     * The constant size (width and height) of a single block.
     */
    public static final int SIZE = 30;

    /**
     * The base color used for the sky (helper constant).
     */
    public static final Color SKY_COLOR = Color.decode("#80C6E5");

    /**
     * Constructs a new Block instance.
     * Initializes the block with fixed dimensions based on the SIZE constant.
     * The block is configured to be immovable and prevents intersections from all directions.
     * @param topLeftCorner The top-left corner position of the block in the world.
     * @param renderable    The visual representation of the block (color/image).
     */
    public Block(Vector2 topLeftCorner, Renderable renderable) {
        super(topLeftCorner, Vector2.ONES.mult(SIZE), renderable);
        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        physics().setMass(GameObjectPhysics.IMMOVABLE_MASS);
    }

    /**
     * Applies a rotation transition to the block.
     * This creates a swaying effect by rotating the block back and forth between angles.
     * used for leaf blocks to simulate wind movement.
     */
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

    /**
     * Applies a size transition to the block.
     * This creates a breathing/fluttering effect by slightly changing the block's dimensions.
     * The duration is randomized to create variation between different blocks (e.g., leaves).
     */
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
