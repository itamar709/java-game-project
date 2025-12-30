package pepse.world.trees;

import danogl.components.ScheduledTask;
import danogl.gui.rendering.OvalRenderable;
import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.world.Block;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

/**
 * Represents a procedurally generated tree composed of trunk, leaves, and fruits blocks.
 *
 * A {@code Tree} is generated deterministically using a given seed. The trunk height and the
 * distribution of leaves and fruits are derived from the seed, and all components are created
 * as {@link Block} objects positioned relative to a given base location.
 *
 * <p>The generated blocks are exposed as lists so that a world manager can add them to the game.
 * Leaves may include scheduled animations (e.g., size/angle transitions).</p>
 *
 * @author Shelly Revivo and Itamar Rahamim
 */
public class Tree {

    private static final Color BASE_TRUNK_COLOR = new Color(100, 50,20);
    private static final int MIN_BLOCKS_IN_TRUNK = 5;
    private static final int MAX_BLOCKS_IN_TRUNK = 15;
    private static final int LEAVES_RADIUS = 4;

    private final int seed;

    /** The blocks that form the tree trunk (tagged {@code "trunk"}). */
    public ArrayList<Block> trunk;
    /** The blocks that form the tree canopy (tagged {@code "leaf"}). */
    public ArrayList<Block> leafs;
    /** The blocks that represent fruits on/near the canopy (tagged {@code "fruit"}). */
    public ArrayList<Block> fruits;

    /**
     * Constructs a new tree rooted at the given location.
     *
     * The trunk height and the placement of leaves and fruits are determined by the provided seed.
     *
     * @param location The base (ground) location from which the tree trunk grows upward.
     * @param seed     A seed used to deterministically generate the tree's structure.
     */
    public Tree(Vector2 location, int seed) {
        Random random = new Random(seed);
        int trunkHeight = random.nextInt(
                MAX_BLOCKS_IN_TRUNK - MIN_BLOCKS_IN_TRUNK + 1) + MIN_BLOCKS_IN_TRUNK;

        //square around tor trunk
        Vector2 leafsLocations = new Vector2(location.x(), location.y() - trunkHeight * Block.SIZE);
        this.seed= seed;

        this.trunk = createTrunk(location, trunkHeight);
        this.leafs = createLeafs(leafsLocations);
        this.fruits = createFruits(leafsLocations);
    }

    /**
     * Creates the trunk blocks starting above the given base location.
     *
     * @param location   The base (ground) location of the trunk.
     * @param trunkHeight The number of blocks in the trunk.
     * @return A list of blocks composing the trunk.
     */
    private ArrayList<Block> createTrunk(Vector2 location, int trunkHeight) {
        ArrayList<Block> trunk = new ArrayList<Block>();
        //cal color
        Renderable renderable = new RectangleRenderable(
                pepse.util.ColorSupplier.approximateColor(BASE_TRUNK_COLOR));

        //for go size time: calculate location, create block
        for (int i = 0; i < trunkHeight; i++) {
            Vector2 locationBlock = new Vector2(location.x(), location.y() - (i + 1)*Block.SIZE);
            Block block = new Block(locationBlock, renderable);
            block.setTag("trunk");
            trunk.add(block);
        }
        return trunk;
    }

    /**
     * Creates leaf blocks in a square area around the canopy location.
     *
     * Leaf positions are sampled with a fixed frequency using the tree seed. Each leaf is also
     * assigned scheduled tasks that may animate it over time.
     *
     * @param leafsLocations The top-of-trunk location around which leaves are generated.
     * @return A list of leaf blocks.
     */
    private ArrayList<Block> createLeafs(Vector2 leafsLocations) {

        ArrayList<Block> leafsList = new java.util.ArrayList<>();
        //Random random = new Random();

        ArrayList<Vector2> location= createBlocksInFreq(leafsLocations, 0.5f, seed);

        for (Vector2 locationBlock : location) {
            Renderable leafRenderable = new RectangleRenderable(
                    pepse.util.ColorSupplier.approximateColor(new Color(50, 200, 30))
            );


            Block leaf = new Block(locationBlock, leafRenderable);
            double time = Math.random() * 3;

            ScheduledTask changeAngle= new ScheduledTask (
                    leaf, (float) time, true, leaf::transitionAngle);

            time = Math.random() * 3;

            ScheduledTask changeSize= new ScheduledTask (
                    leaf, (float) time, true, leaf::transitionSize);


            leaf.setTag("leaf");
            leafsList.add(leaf);
        }
        return leafsList;

    }

    /**
     * Creates fruit blocks in a square area around the canopy location.
     *
     * Fruit positions are sampled with a low frequency using the tree seed. Fruits are not created
     * at coordinates occupied by trunk blocks. Fruit color is chosen deterministically per position.
     *
     * @param leafsLocations The canopy location around which fruits are generated.
     * @return A list of fruit blocks.
     */
    private ArrayList<Block> createFruits(Vector2 leafsLocations) {

        ArrayList<Block> fruitsList = new java.util.ArrayList<>();
        //Random random = new Random();

        java.util.HashSet<String> trunkPositions = new java.util.HashSet<>();
        for (Block b : this.trunk) {
            Vector2 p = b.getTopLeftCorner();
            trunkPositions.add(p.x() + "," + p.y());
        }

        ArrayList<Vector2> location= createBlocksInFreq(leafsLocations, 0.02f, seed);

        for (Vector2 locationBlock : location) {
            if (trunkPositions.contains(locationBlock.x() + "," + locationBlock.y())) {
                continue;
            }

            int fruitSeed = java.util.Objects.hash(locationBlock.x(), locationBlock.y(), seed);
            Random fruitRandom = new Random(fruitSeed);
            Color baseColor = (fruitRandom.nextFloat() < 0.5) ?
                    new Color(150, 50, 150) : new Color(230, 200, 50);

            Block fruit = new Block(locationBlock, new OvalRenderable(baseColor));
            fruit.setTag("fruit");
            fruitsList.add(fruit);


        }
        return fruitsList;

    }

    /**
     * Samples block positions in a square grid around a center location using a fixed probability.
     * The sampling is deterministic for a given seed. The returned positions are aligned to the
     * world's block grid.
     *
     * @param location The center location of the sampled area.
     * @param freq     The probability of including each grid position.
     * @param seed     A seed controlling deterministic sampling.
     * @return A list of sampled positions.
     */
    private static ArrayList<Vector2> createBlocksInFreq(Vector2 location, float freq, int seed) {
        ArrayList<Vector2> vectorList = new java.util.ArrayList<>();
        Random random = new Random(seed);

        for (int i = -LEAVES_RADIUS; i <= LEAVES_RADIUS; i++) {
            for (int j = -LEAVES_RADIUS; j <= LEAVES_RADIUS; j++) {

                if (random.nextFloat() < freq) {

                    Vector2 pos = new Vector2(
                            location.x() + (i * Block.SIZE),
                            location.y() + (j * Block.SIZE)
                    );
                    vectorList.add(pos);
                }
            }
        }
        return vectorList;
    }
}
