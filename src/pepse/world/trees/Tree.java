package pepse.world.trees;

import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.components.ScheduledTask;
import danogl.components.Transition;
import danogl.gui.rendering.OvalRenderable;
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

    private final int seed;

    /////////////////////////PRIVATE FIELDS////////////////////////////////////////

    public ArrayList<Block> trunk;
    public ArrayList<Block> leafs;
    public ArrayList<Block> fruits;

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
