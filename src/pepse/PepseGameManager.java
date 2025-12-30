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

/**
 * The main game manager for the PEPSE game.
 * This class is responsible for initializing the game world, managing the infinite terrain generation,
 * handling the day-night cycle, and orchestrating the interactions between the avatar and the environment.
 *
 * @author Shelly Revivo and Itamar Rahamim
 */
public class PepseGameManager extends GameManager {

    private static final int CHUNK_SIZE = 500;
    private static final float GAME_PERIOD=30F;
    private static final Vector2 ENERGY_PLACEMENT= new Vector2(50, 50);
    private static final Vector2 ENERGY_DIMENSION=  new Vector2(100, 30);

    private GameObject taskAnchor;
    private Terrain terrain;
    private Flora flora;
    private WindowController windowController;
    private float leftX;
    private float rightX;

    public Consumer<Float> updateEnergyUi;

    /**
     * Initializes the game resources, objects, and state.
     * This method sets up the sky, sun, night cycle, terrain, avatar, and UI.
     * It also configures the camera to follow the avatar.
     *
     * @param imageReader      Contains a single method: readImage, which reads an image from disk.
     * @param soundReader      Contains a single method: readSound, which reads a wav file from disk.
     * @param inputListener    Contains a single method: isKeyPressed, which returns whether a given key is currently pressed by the user or not.
     * @param windowController Contains an array of helpful, self-explanatory methods to control the window size.
     */
    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader,
                               UserInputListener inputListener, WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);

        // Seed initialization for consistent random generation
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

        createEnvironment();
        this.updateEnergyUi= createEnergyUi();

        // Initialize the initial world chunks
        initializeGameInRange(minX, maxX);

        this.rightX = maxX;
        this.leftX = minX;

        // Create and place the Avatar
        createAvatar(imageReader, inputListener);

        crateAnchor();

        // Debug/Test Object (Red Block)//////////////////////////////////////////////////////////
        Vector2 testBlockPos = new Vector2(100, terrain.getSnappedGroundHeightAt(100) - Block.SIZE);

        Renderable redRenderable = new RectangleRenderable(Color.RED);

        GameObject testBlock = new GameObject(
                testBlockPos,
                new Vector2(Block.SIZE, Block.SIZE),
                redRenderable
        );

        this.gameObjects().addGameObject(testBlock, Layer.DEFAULT);
    }

    /**
     * Generates terrain and trees within a specific range of X coordinates.
     * This method is used both during initialization and during the infinite world update loop.
     *
     * @param minX The starting X coordinate.
     * @param maxX The ending X coordinate.
     */
    public void initializeGameInRange(float minX, float maxX){

        // Generate terrain blocks
        List<Block> blockList = terrain.createInRange((int)minX, (int)maxX);

        for(Block block : blockList){
            gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);
        }

        // Generate trees (trunks, leaves, fruits)
        //int padding = Block.SIZE * 5;
        ArrayList<Tree> trees = flora.createInRange((int)minX, (int)maxX);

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

    /**
     * Updates the game state every frame.
     * Handles the infinite world generation logic by creating new chunks ahead of the camera
     * and removing old chunks behind it.
     *
     * @param deltaTime The time elapsed since the last frame.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        float cameraX = camera().getCenter().x();
        float halfWindowWidth = windowController.getWindowDimensions().x() / 2;
        float safeMargin = halfWindowWidth * 2;

        // Generate new world to the right if needed
        if (cameraX + halfWindowWidth > rightX) {
            initializeGameInRange(rightX, rightX + CHUNK_SIZE);
            float deleteUntilX = cameraX - halfWindowWidth - safeMargin;
            removeOldObjects(leftX, cameraX - halfWindowWidth - safeMargin);
            rightX += CHUNK_SIZE;
            leftX = deleteUntilX;
        }

        // Generate new world to the left if needed
        if (cameraX - halfWindowWidth < leftX) {
            initializeGameInRange(leftX - CHUNK_SIZE, leftX);
            float deleteFromX = cameraX + halfWindowWidth + safeMargin;
            removeOldObjects(cameraX + halfWindowWidth + safeMargin, rightX);
            rightX = deleteFromX;
            leftX -= CHUNK_SIZE;
        }
    }


    /**
     * Temporarily removes an object from the game and schedules its return.
     * Used mainly for fruit regeneration logic.
     *
     * @param gameObject The object to be removed and later respawned.
     */
    public void removeObjectTemp(GameObject gameObject){
        ScheduledTask task=  new ScheduledTask(
                taskAnchor,
                GAME_PERIOD,
                false,
                () -> {
                    float x = gameObject.getTopLeftCorner().x();
                    if (x >= leftX && x <= rightX) {
                        gameObjects().addGameObject(gameObject, Layer.DEFAULT);
                    }
                }
        );

        gameObjects().removeGameObject(gameObject);
    }

    ////////////////////////////////////////PRIVATE METHODS////////////////////////////

    /**
     * Creates and adds the static environmental game objects (sky, night overlay, sun, and sun halo)
     * to the appropriate layers.
     * The environment objects are sized according to the window dimensions and are added to the
     * background/foreground layers to produce the global visual atmosphere.
     */
    private void createEnvironment(){
        // Create Sky
        GameObject sky= Sky.create(windowController.getWindowDimensions());
        int skyLayer = Layer.BACKGROUND;
        gameObjects().addGameObject(sky, skyLayer);

        // Create Night effect (Dark overlay)
        GameObject night= Night.create(windowController.getWindowDimensions(), GAME_PERIOD/2);
        gameObjects().addGameObject(night, Layer.FOREGROUND);

        // Create Sun
        GameObject sun= Sun.create(windowController.getWindowDimensions(), GAME_PERIOD);
        gameObjects().addGameObject(sun, Layer.BACKGROUND);

        // Create Sun Halo
        GameObject sunHalo= SunHalo.create(sun);
        gameObjects().addGameObject(sunHalo, Layer.BACKGROUND);
    }

    /**
     * Creates the on-screen energy UI element and returns a callback for updating it.
     * The returned {@link java.util.function.Consumer} should be invoked with the current energy value
     * (as a percentage) whenever the energy changes, and it will update the displayed text accordingly.
     *
     * @return A callback that updates the energy text UI when provided with the current energy value.
     */
    private Consumer<Float> createEnergyUi() {
        TextRenderable energyTextRenderable = new TextRenderable("Energy: 100%");
        GameObject energyTextObject = new GameObject(ENERGY_PLACEMENT, ENERGY_DIMENSION,
                energyTextRenderable);
        energyTextObject.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);

        gameObjects().addGameObject(energyTextObject, Layer.UI);

        // Callback to update the energy text
        Consumer<Float> updateEnergyUi =
                energy -> {energyTextRenderable.setString("Energy: " + energy.intValue() + "%");};

        return updateEnergyUi;
    }

    /**
     * Creates the avatar, places it at the center of the screen above the terrain, and sets the camera
     * to follow it.
     * The avatar is positioned using the terrain height at the horizontal midpoint of the window.
     * The method also connects the avatar to the energy UI updater and an object-removal callback.
     *
     * @param imageReader     Used by the avatar to load and render its sprites/animations.
     * @param inputListener   Used by the avatar to read user input and respond to controls.
     */
    private void createAvatar(ImageReader imageReader,
                              UserInputListener inputListener){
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

        // Setup Camera to follow the avatar
        Vector2 vec= new Vector2((int)windowController.getWindowDimensions().x()-placement.x(),
                (int)(windowController.getWindowDimensions().y()-placement.y()));

        setCamera(new Camera(avatar, Vector2.ZERO, windowController.getWindowDimensions(),
                windowController.getWindowDimensions()));
    }

    /**
     * Creates an invisible "anchor" {@link GameObject} used for scheduling tasks.
     * Some frameworks require a {@link GameObject} context for {@link danogl.components.ScheduledTask}s.
     * This method creates such an object, stores it in {@code taskAnchor}, and adds it to a background layer.
     */
    private void crateAnchor(){
        this.taskAnchor = new GameObject(Vector2.ZERO, Vector2.ZERO, null);
        this.gameObjects().addGameObject(taskAnchor, Layer.BACKGROUND);
    }

    /**
     * Removes world objects that are outside the active horizontal range in order to save memory.
     * The method scans the current game object collection and removes objects tagged as
     * {@code "ground"}, {@code "trunk"}, {@code "leaf"}, or {@code "fruit"} that are no longer relevant.
     * Objects are removed from different layers depending on their tag.
     *
     * @param minX The minimum x-coordinate (inclusive) of the active game range.
     * @param maxX The maximum x-coordinate (inclusive) of the active game range.
     */
    private void removeOldObjects(float minX, float maxX) {
        List<GameObject> toRemove = new ArrayList<>();
        for (GameObject obj : gameObjects()) {
            String tag = obj.getTag();
            if (tag == null) continue;
            if (tag.equals("ground") || tag.equals("trunk") || tag.equals("leaf") || tag.equals("fruit")) {
                float objX = obj.getTopLeftCorner().x();
                if (objX >= minX && objX <= maxX) {
                    toRemove.add(obj);
                }
            }
        }

        for (GameObject obj : toRemove) {
            String tag = obj.getTag();
            if (tag == null) continue;

            if (tag.equals("fruit")) {
                gameObjects().removeGameObject(obj, Layer.DEFAULT);
            } else if (tag.equals("leaf")) {
                gameObjects().removeGameObject(obj, Layer.STATIC_OBJECTS + 1);
            } else {
                // ground / trunk
                gameObjects().removeGameObject(obj, Layer.STATIC_OBJECTS);
            }
        }
    }

    /**
     * The main entry point of the application.
     *
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        new PepseGameManager().run();
    }
}
