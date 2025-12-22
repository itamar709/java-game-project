package pepse.world;

import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.awt.*;
import java.util.List;
import java.util.Random;

public class Terrain {
    private static final Color BASE_GROUND_COLOR = new Color(212, 123,74);
    public static final int TERRAIN_DEPTH= 20;
    private static float groundHeightAt0;

    //private final Random random;
    private static final float TERRAIN_AMPLITUDE = 80f;
    private static final float TERRAIN_FREQUENCY = 0.005f;




    Vector2 windowDimensions;
    int seed;

    public Terrain(Vector2 windowDimensions, int seed) {
        this.windowDimensions = windowDimensions;
        this.seed = seed;
        this.groundHeightAt0= windowDimensions.y()*2/3;
        //this.random = new Random(seed);

    }
    public float groundHeightAt(float x) {
        return groundHeightAt0 +
                TERRAIN_AMPLITUDE *
                        (float)Math.sin((x + seed) * TERRAIN_FREQUENCY);
    }

    public float getSnappedGroundHeightAt(float x) {
        float rawY = groundHeightAt(x);
        return (float) Math.floor(rawY / Block.SIZE) * Block.SIZE;
    }


    public List<Block> createInRange(int minX, int maxX)
    {
        List<Block> blocks = new java.util.ArrayList<>();

        //
        int firstBlockX = (int) Math.floor((float) minX / Block.SIZE) * Block.SIZE;
        int lastBlockX = (int) Math.floor((float) maxX / Block.SIZE) * Block.SIZE;

        for (int x = firstBlockX; x <= lastBlockX; x += Block.SIZE) {
            //
            float currentGroundHeight = groundHeightAt(x);
            int topBlockY = (int) Math.floor(groundHeightAt(x) / Block.SIZE) * Block.SIZE;

            //
            for (int i = 0; i < TERRAIN_DEPTH; i++) {
                Vector2 location = new Vector2(x, topBlockY + (i * Block.SIZE));

                int blockSeed = Math.abs(java.util.Objects.hash(x, (int)location.y(), seed));
                blockSeed = blockSeed % 1000;
                Color color =
                        pepse.util.ColorSupplier.approximateColor(BASE_GROUND_COLOR, blockSeed/100);


                //
                Renderable renderable = new RectangleRenderable(color);

                Block block = new Block(location, renderable);
                block.setTag("ground");
                blocks.add(block);
            }
        }
        return blocks;
    }

    public static float getGroundHeightAt0(){
        return groundHeightAt0;
    }

}
