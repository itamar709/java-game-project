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
    private int seed;

    public Flora(Function<Float, Float> getGroundHeightAt,   Vector2 forbiddenLocation, int seed) {
        this.getGroundHeightAt = getGroundHeightAt;
        this.forbiddenLocation = forbiddenLocation;
        this.seed = seed;
    }

    public ArrayList<Tree> createInRange(int minX, int maxX) {
        ArrayList<Tree> trees = new ArrayList<>();

        int step = Block.SIZE * 6;

        // עיגול להתחלה לפי ה-step (לא לפי Block.SIZE)
        int startX = (int) Math.floor((float) minX / step) * step;

        for (int x = startX; x < maxX; x += step) {

            int mixedSeed = java.util.Objects.hash(x, seed);
            Random random = new Random(mixedSeed);

            boolean isInsideAvatar = x >= forbiddenLocation.x() - Block.SIZE * 2 &&
                    x <= (forbiddenLocation.x() + Avatar.DIMENSIONS.x() + Block.SIZE * 2);

            // הסתברות: כוונו לפי כמה עצים אתם רוצים
            if (!isInsideAvatar && random.nextFloat() < 0.4f) {
                float y = getGroundHeightAt.apply((float) x);
                trees.add(new Tree(new Vector2(x, y), mixedSeed));
            }
        }
        return trees;
    }
}
