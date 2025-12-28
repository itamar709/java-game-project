package pepse.world;

import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.awt.*;
import java.util.List;
import java.util.Random;

/**
 * Responsible for generating the game terrain.
 * This class manages the creation of ground blocks and calculates the ground height
 * at any given x-coordinate using a procedural generation algorithm (sine wave).
 * It ensures that the terrain is consistent based on a given seed.
 *
 * @author Shelly and Itamar
 */
public class Terrain {
    private static final Color BASE_GROUND_COLOR = new Color(212, 123,74);
    public static final int TERRAIN_DEPTH= 20;
    private static float groundHeightAt0;

    // Parameters for the sine wave terrain generation
    private static final float TERRAIN_AMPLITUDE = 80f;
    private static final float TERRAIN_FREQUENCY = 0.005f;

    Vector2 windowDimensions;
    int seed;

    /**
     * Initializes the Terrain generator.
     * Sets the base ground height relative to the window dimensions.
     *
     * @param windowDimensions The dimensions of the game window.
     * @param seed             A seed for the random number generator to ensure reproducible terrain.
     */
    public Terrain(Vector2 windowDimensions, int seed) {
        this.windowDimensions = windowDimensions;
        this.seed = seed;
        this.groundHeightAt0= windowDimensions.y()*2/3;
        //this.random = new Random(seed);

    }

    /**
     * Calculates the exact ground height (y-coordinate) at a specific x-coordinate.
     * The calculation uses a sine function combined with the seed to create a wavy terrain.
     *
     * @param x The x-coordinate in the game world.
     * @return The calculated y-coordinate of the ground surface at x.
     */
    public float groundHeightAt(float x) {
        return groundHeightAt0 +
                TERRAIN_AMPLITUDE *
                        (float)Math.sin((x + seed) * TERRAIN_FREQUENCY);
    }

    /**
     * Returns the ground height at a given x-coordinate, snapped to the nearest block grid.
     * This is useful for placing objects (like trees or the avatar) precisely on top of a block.
     *
     * @param x The x-coordinate in the game world.
     * @return The y-coordinate of the top of the ground block at x.
     */
    public float getSnappedGroundHeightAt(float x) {
        float rawY = groundHeightAt(x);
        return (float) Math.floor(rawY / Block.SIZE) * Block.SIZE;
    }

    /**
     * Creates a list of ground blocks within a specified x-coordinate range.
     * The method fills the terrain from the surface down to a defined depth.
     *
     * @param minX The starting x-coordinate for block creation.
     * @param maxX The ending x-coordinate for block creation.
     * @return A list of Block objects representing the ground in the given range.
     */
    public List<Block> createInRange(int minX, int maxX)
    {
        List<Block> blocks = new java.util.ArrayList<>();

        // Align the range to the block grid
        int firstBlockX = (int) Math.floor((float) minX / Block.SIZE) * Block.SIZE;
        int lastBlockX = (int) Math.floor((float) maxX / Block.SIZE) * Block.SIZE;

        for (int x = firstBlockX; x <= lastBlockX; x += Block.SIZE) {

            // Calculate the height of the surface block at this x
            float currentGroundHeight = groundHeightAt(x);
            int topBlockY = (int) Math.floor(groundHeightAt(x) / Block.SIZE) * Block.SIZE;

            // Create a column of blocks downwards (Depth)
            for (int i = 0; i < TERRAIN_DEPTH; i++) {
                Vector2 location = new Vector2(x, topBlockY + (i * Block.SIZE));

                // Generate a pseudo-random color variation based on position and seed
                // This ensures the color remains consistent for the same block across frames/runs.
                int blockSeed = Math.abs(java.util.Objects.hash(x, (int)location.y(), seed));
                blockSeed = blockSeed % 1000;
                Color color =
                        pepse.util.ColorSupplier.approximateColor(BASE_GROUND_COLOR, blockSeed/100);

                Renderable renderable = new RectangleRenderable(color);

                Block block = new Block(location, renderable);
                block.setTag("ground");
                blocks.add(block);
            }
        }
        return blocks;
    }

    /**
     * Returns the base ground height determined at X=0.
     *
     * @return The base y-coordinate of the ground.
     */
    public static float getGroundHeightAt0(){
        return groundHeightAt0;
    }

}
