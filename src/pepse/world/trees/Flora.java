package pepse.world.trees;

import danogl.util.Vector2;
import pepse.world.Block;
import pepse.world.avatar.Avatar;

import java.util.ArrayList;
import java.util.Random;
import java.util.function.Function;

public class Flora {

    private Function<Float, Float> getGroundHeightAt;
    private Vector2 forbiddenLocation;

    public Flora(Function<Float, Float> getGroundHeightAt,   Vector2 forbiddenLocation) {
        this.getGroundHeightAt = getGroundHeightAt;
        this.forbiddenLocation = forbiddenLocation;
    }

    public ArrayList<Tree> createInRange(int minX, int maxX) {
        ArrayList<Tree> trees = new ArrayList<>();
        Random random = new Random();
        int x= minX;
        boolean isInsideAvatar = x >= forbiddenLocation.x() && x <= (forbiddenLocation.x() + Avatar.DIMENSIONS.x());

        for (x = minX; x < maxX; x += Block.SIZE) {
            if (random.nextFloat() < 0.3f && !isInsideAvatar) {
                Tree tree = new Tree(new Vector2(x, getGroundHeightAt.apply((float)x)));
                trees.add(tree);

                x += Block.SIZE * 7;
            }

        }
        return trees;
    }
}
