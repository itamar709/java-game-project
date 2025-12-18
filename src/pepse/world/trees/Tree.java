package pepse.world.trees;

import danogl.GameObject;
import danogl.components.Transition;
import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.world.Block;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Tree {

    private static final Color BASE_TRUNK_COLOR = new Color(100, 50,20);
    private static final int MIN_BLOCKS_IN_TRUNK = 5;
    private static final int MAX_BLOCKS_IN_TRUNK = 15;
    private static final int LEAVES_RADIUS = 4;

    /// //////////////////////////////////////////////////////////////
    public ArrayList<Block> trunk;
    public ArrayList<Block> leafs;

    public Tree(Vector2 location) {
        Random random = new Random();
        int trunkHeight = random.nextInt(
                MAX_BLOCKS_IN_TRUNK - MIN_BLOCKS_IN_TRUNK + 1) + MIN_BLOCKS_IN_TRUNK;
        Vector2 leafsLocations = new Vector2(location.x(), location.y() - trunkHeight * Block.SIZE);

        this.trunk = createTrunk(location, trunkHeight);
        this.leafs = createLeafs(leafsLocations);
    }

    public static ArrayList<Block> createTrunk(Vector2 location, int trunkHeight) {
        ArrayList<Block> trunk = new ArrayList<Block>();
        //cal color
        Renderable renderable = new RectangleRenderable(
                pepse.util.ColorSupplier.approximateColor(BASE_TRUNK_COLOR));

        //for go size time: calculate location, create block
        for (int i = 0; i < trunkHeight; i++) {
            Vector2 locationBlock = new Vector2(location.x(), location.y() - (i + 1)*Block.SIZE);
            Block block = new Block(locationBlock, renderable);
            trunk.add(block);
        }
        return trunk;
    }

    public static ArrayList<Block> createLeafs(Vector2 leafsLocations) {

        ArrayList<Block> leavesList = new java.util.ArrayList<>();
        Random random = new Random();

        for (int i = -LEAVES_RADIUS; i <= LEAVES_RADIUS; i++) {
            for (int j = -LEAVES_RADIUS; j <= LEAVES_RADIUS; j++) {

                if (random.nextFloat() < 0.5f) {

                    Vector2 leafPos = new Vector2(
                            leafsLocations.x() + (i * Block.SIZE),
                            leafsLocations.y() + (j * Block.SIZE)
                    );

                    Renderable leafRenderable = new RectangleRenderable(
                            pepse.util.ColorSupplier.approximateColor(new Color(50, 200, 30))
                    );

                    Block leaf = new Block(leafPos, leafRenderable);
                    Transition<Float> transition = new Transition<Float>(
                            leaf,
                            leaf.renderer()::setRenderableAngle,
                            -15f, // זווית התחלה במעלות
                            15f,
                            Transition.LINEAR_INTERPOLATOR_FLOAT,
                            3,
                            Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                            null);

                    new Transition<Vector2>(
                            leaf,
                            leaf::setDimensions,
                            new Vector2(Block.SIZE, Block.SIZE),
                            new Vector2(Block.SIZE - 3, Block.SIZE - 3),
                            Transition.LINEAR_INTERPOLATOR_VECTOR,
                            (float)(1 + random.nextFloat()),
                            Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                            null);


                    leaf.setTag("leaf");

                    leavesList.add(leaf);
                }
            }
        }
        return leavesList;

    }

}
