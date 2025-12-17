package pepse.world;

import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.awt.*;
import java.util.List;

public class Terrain {
    private static final Color BASE_GROUND_COLOR = new Color(212, 123,74);
    public static final int TERRAIN_DEPTH= 20;
    private static float groundHeightAt0;

    Vector2 windowDimensions;
    int seed;

    public Terrain(Vector2 windowDimensions, int seed) {
        this.windowDimensions = windowDimensions;
        this.seed = seed;
        this.groundHeightAt0= windowDimensions.y()*2/3;
    }
    public float groundHeightAt(float x) {return groundHeightAt0;}


    public List<Block> createInRange(int minX, int maxX)
    {
        List<Block> blocks = new java.util.ArrayList<>();

        //
        int firstBlockX = (int) Math.floor((float) minX / Block.SIZE) * Block.SIZE;
        int lastBlockX = (int) Math.floor((float) maxX / Block.SIZE) * Block.SIZE;

        for (int x = firstBlockX; x <= lastBlockX; x += Block.SIZE) {
            //
            float currentGroundHeight = groundHeightAt(x);
            int topBlockY = (int) Math.floor(groundHeightAt(60) / Block.SIZE) * Block.SIZE;

            //
            for (int i = 0; i < TERRAIN_DEPTH; i++) {
                Vector2 location = new Vector2(x, topBlockY + (i * Block.SIZE));

                //
                Renderable renderable = new RectangleRenderable(
                        pepse.util.ColorSupplier.approximateColor(BASE_GROUND_COLOR));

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
