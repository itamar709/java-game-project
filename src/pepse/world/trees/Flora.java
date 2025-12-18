package pepse.world.trees;

import danogl.util.Vector2;
import pepse.world.Block;

import java.util.ArrayList;
import java.util.Random;
import java.util.function.Function;

public class Flora {

    private Function<Float, Float> getGroundHeightAt;

    public Flora(Function<Float, Float> getGroundHeightAt) {
        this.getGroundHeightAt = getGroundHeightAt;
    }

    public ArrayList<Tree> createInRange(int minX, int maxX) {
        ArrayList<Tree> trees = new ArrayList<>();
        Random random = new Random();

        for (int x = minX; x < maxX; x += Block.SIZE) {
            if (random.nextFloat() < 0.3f) {
                Tree tree = new Tree(new Vector2(x, getGroundHeightAt.apply((float)x)));
                trees.add(tree);

                x += Block.SIZE * 7;
            }

        }
        return trees;
    }
}
