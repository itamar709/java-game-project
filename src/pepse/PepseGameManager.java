package pepse;

import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.components.ScheduledTask;
import danogl.gui.ImageReader;
import danogl.gui.SoundReader;
import danogl.gui.UserInputListener;
import danogl.gui.WindowController;
import danogl.gui.rendering.Camera;
import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;
import pepse.world.Block;
import pepse.world.Sky;
import pepse.world.Terrain;
import pepse.world.avatar.Avatar;
import pepse.world.daynight.Night;
import pepse.world.daynight.Sun;
import pepse.world.daynight.SunHalo;
import pepse.world.trees.Flora;
import pepse.world.trees.Tree;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class PepseGameManager extends GameManager {

    private GameObject taskAnchor;
    private Terrain terrain;
    private Flora flora;
    private WindowController windowController;

    private static final int CHUNK_SIZE = 500;

    private float leftX;
    private float rightX;


    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader,
                               UserInputListener inputListener, WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);


        /// ///////////////////////////////////////////////////////////////////////////////////////
        int seed = (int) System.currentTimeMillis();
        this.terrain = new Terrain(windowController.getWindowDimensions(), seed);
        Vector2 initialPlacement = new Vector2(windowController.getWindowDimensions().x() / 2, 0);
        this.flora = new Flora(terrain::getSnappedGroundHeightAt, initialPlacement, seed);

        this.leftX = 0;
        this.rightX = 0;

        this.windowController=windowController;

        float windowWidth = windowController.getWindowDimensions().x();

        int buffer = (int) windowWidth / 2;
        float minX = -buffer;
        float maxX = windowWidth + buffer;

        //sky
        GameObject sky= Sky.create(windowController.getWindowDimensions());
        int skyLayer = Layer.BACKGROUND;
        gameObjects().addGameObject(sky, skyLayer);

        //terrain
//        Terrain terrain= new Terrain(windowController.getWindowDimensions(), 0);
//        List<Block> blockList = terrain.createInRange(0, (int)windowController.getWindowDimensions().x());
//
//        for(Block block : blockList){
//            gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);
//        }

        //night
        GameObject night= Night.create(windowController.getWindowDimensions(), 15);
        gameObjects().addGameObject(night, Layer.FOREGROUND);

        //sun
        GameObject sun= Sun.create(windowController.getWindowDimensions(), 30);
        gameObjects().addGameObject(sun, Layer.BACKGROUND);

        //sunHalo
        GameObject sunHalo= SunHalo.create(sun);
        gameObjects().addGameObject(sunHalo, Layer.BACKGROUND);

        //energy
        TextRenderable energyTextRenderable = new TextRenderable("Energy: 100%");
        GameObject energyTextObject = new GameObject(new Vector2(50, 50), new Vector2(100, 30),
                energyTextRenderable);
        energyTextObject.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);

        gameObjects().addGameObject(energyTextObject, Layer.UI);

        Consumer<Float> updateEnergyUi =
                energy -> {energyTextRenderable.setString("Energy: " + energy.intValue() + "%");};

        //world
        initializeGameInRange(minX, maxX);

        this.rightX = maxX;
        this.leftX = minX;

        //Avatar
        float x = windowController.getWindowDimensions().x() / 2; //half screen width.
        float groundY = terrain.groundHeightAt(x); //the ground height at point x

        Vector2 placement = new Vector2(x, groundY - Avatar.DIMENSIONS.y()
        );

        Avatar avatar = new Avatar(
                placement,
                inputListener,
                imageReader,
                updateEnergyUi,
                this::removeObjectTemp
        );

        gameObjects().addGameObject(avatar, Layer.DEFAULT);

        // בתוך initializeGame, אחרי יצירת המצלמה או האווטאר:

// 1. הגדרת מיקום (למשל, קצת מעל האדמה בנקודת ההתחלה)
        Vector2 testBlockPos = new Vector2(100, terrain.getSnappedGroundHeightAt(100) - Block.SIZE);

// 2. יצירת רנדרבל אדום
        Renderable redRenderable = new RectangleRenderable(Color.RED);

// 3. יצירת הבלוק
        GameObject testBlock = new GameObject(
                testBlockPos,
                new Vector2(Block.SIZE, Block.SIZE),
                redRenderable
        );

// 4. הוספה למשחק בשכבה נראית (למשל Layer.DEFAULT)
        this.gameObjects().addGameObject(testBlock, Layer.DEFAULT);


        //ogen
        this.taskAnchor = new GameObject(Vector2.ZERO, Vector2.ZERO, null);
        this.gameObjects().addGameObject(taskAnchor, Layer.BACKGROUND);

        //camera
        Vector2 vec= new Vector2((int)windowController.getWindowDimensions().x()-placement.x(),
                (int)(windowController.getWindowDimensions().y()-placement.y()));

        setCamera(new Camera(avatar, Vector2.ZERO, windowController.getWindowDimensions(),
                windowController.getWindowDimensions()));


    }

    public void initializeGameInRange(float minX, float maxX){

        //terrain
        List<Block> blockList = terrain.createInRange((int)minX, (int)maxX);

        for(Block block : blockList){
            gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);
        }

        int padding = Block.SIZE * 5;
        ArrayList<Tree> trees = flora.createInRange((int)minX - padding, (int)maxX + padding);

        for(Tree tree : trees){
            for(Block block : tree.trunk) {
                gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);
            }

            for(Block block : tree.leafs){
                gameObjects().addGameObject(block, Layer.STATIC_OBJECTS + 1);
            }

            for (Block block : tree.fruits) {
                gameObjects().addGameObject(block, Layer.DEFAULT);
            }

        }

    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        float cameraX = camera().getCenter().x();
        float halfWindowWidth = windowController.getWindowDimensions().x() / 2;
        float safeMargin = halfWindowWidth * 2;

        if (cameraX + halfWindowWidth > rightX) {
            initializeGameInRange(rightX, rightX + CHUNK_SIZE);
            float deleteUntilX = cameraX - halfWindowWidth - safeMargin;
            removeOldObjects(leftX, cameraX - halfWindowWidth - safeMargin);
            rightX += CHUNK_SIZE;
            leftX = deleteUntilX;
        }

        if (cameraX - halfWindowWidth < leftX) {
            initializeGameInRange(leftX - CHUNK_SIZE, leftX);
            float deleteFromX = cameraX + halfWindowWidth + safeMargin;
            removeOldObjects(cameraX + halfWindowWidth + safeMargin, rightX);
            rightX = deleteFromX;
            leftX -= CHUNK_SIZE;
        }
    }

    private void removeOldObjects(float minX, float maxX) {
        for (GameObject obj : gameObjects()) {
            float objX = obj.getTopLeftCorner().x();
            if (obj.getTag().equals("ground") || obj.getTag().equals("trunk") || obj.getTag().equals("leaf")) {
                if (objX >= minX && objX <= maxX) {
                    gameObjects().removeGameObject(obj, Layer.STATIC_OBJECTS);
                    gameObjects().removeGameObject(obj, Layer.STATIC_OBJECTS + 1);
                }
            }
        }
    }

    public void removeObjectTemp(GameObject gameObject){
        ScheduledTask task=  new ScheduledTask(
                taskAnchor,
                30f,
                false,
                () -> gameObjects().addGameObject(gameObject, Layer.DEFAULT)
        );

        gameObjects().removeGameObject(gameObject);
    }

    public static void main(String[] args) {
        new PepseGameManager().run();
    }
}
