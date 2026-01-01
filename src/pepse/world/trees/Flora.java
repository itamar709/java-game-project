package pepse.world.trees;

import danogl.util.Vector2;
import pepse.world.Block;
import pepse.world.avatar.Avatar;
import java.util.ArrayList;
import java.util.Random;
import java.util.function.Function;

/**
 * Generates trees (flora) in a given horizontal range based on a deterministic seed and terrain height.
 * The flora generator places trees at fixed horizontal intervals and uses a pseudo-random decision
 * (derived from the given seed and the x-coordinate) to decide whether to create a tree at each
 * candidate location. A configurable forbidden region around the avatar is excluded from tree
 * placement.
 *
 * @author Shelly Revivo and Itamar Rahamim
 */
public class Flora {

    private final Function<Float, Float> getGroundHeightAt;
    private final Vector2 forbiddenLocation;
    private final int seed;

    /**
     * Constructs a flora generator with the given terrain-height function, forbidden location, and seed.
     *
     * @param getGroundHeightAt A function that returns the ground height (y) for a given x-coordinate.
     * @param forbiddenLocation The position used to define a horizontal region in which
     *                          trees are not created.
     * @param seed              A seed used to deterministically randomize tree placement.
     */
    public Flora(Function<Float, Float> getGroundHeightAt,   Vector2 forbiddenLocation, int seed) {
        this.getGroundHeightAt = getGroundHeightAt;
        this.forbiddenLocation = forbiddenLocation;
        this.seed = seed;
    }

    /**
     * Creates trees whose x-coordinates fall within the given range.
     * Trees are considered at fixed horizontal steps. For each candidate x, the method deterministically
     * decides whether to place a tree based on the provided seed and excludes positions that fall within
     * a forbidden region around the avatar.
     * @param minX The minimum x-coordinate (inclusive) of the range to populate.
     * @param maxX The maximum x-coordinate (exclusive) of the range to populate.
     * @return A list of newly created {@link Tree} objects in the requested range.
     */
    public ArrayList<Tree> createInRange(int minX, int maxX) {
        ArrayList<Tree> trees = new ArrayList<>();

        int step = Block.SIZE * 6;

        int startX = (int) Math.floor((float) minX / step) * step;

        for (int x = startX; x < maxX; x += step) {

            int mixedSeed = java.util.Objects.hash(x, seed);
            Random random = new Random(mixedSeed);

            boolean isInsideAvatar = x >= forbiddenLocation.x() - Block.SIZE * 2 &&
                    x <= (forbiddenLocation.x() + Avatar.DIMENSIONS.x() + Block.SIZE * 2);

            if (!isInsideAvatar && random.nextFloat() < 0.4f) {
                float y = getGroundHeightAt.apply((float) x);
                trees.add(new Tree(new Vector2(x, y), mixedSeed));
            }
        }
        return trees;
    }
}
