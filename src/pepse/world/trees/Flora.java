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

        // עיגול לבלוק הקרוב ביותר
        int startX = (int) Math.floor((float) minX / Block.SIZE) * Block.SIZE;

        for (int x = startX; x < maxX; x += Block.SIZE) {

            // כאן הקסם: במקום להשתמש רק ב-x, אנחנו "מערבבים" אותו עם מספר גדול.
            // זה גורם לזרע של x=30 להיות שונה לגמרי מהזרע של x=60.
            int mixedSeed = java.util.Objects.hash(x, seed);
            Random random = new Random(mixedSeed);

            // בדיקה שהעץ לא צומח על האווטאר (טווח קטן של 2 בלוקים)
            boolean isInsideAvatar = x >= forbiddenLocation.x() - Block.SIZE * 2 &&
                    x <= (forbiddenLocation.x() + Avatar.DIMENSIONS.x() + Block.SIZE * 2);

            // הגרלה של 10% סיכוי לעץ
            if (random.nextFloat() < 0.1f) {
                if (!isInsideAvatar) {
                    float y = getGroundHeightAt.apply((float)x);

                    // אנחנו שולחים את ה-mixedSeed לבנאי של Tree
                    // הערה: את צריכה לעדכן את הבנאי של Tree שיקבל (Vector2, int)
                    trees.add(new Tree(new Vector2(x, y), mixedSeed));

                    // דילוג כדי שלא יהיה יער צפוף מדי
                    x += Block.SIZE * 5;
                }
            }
        }
        return trees;
    }
}
