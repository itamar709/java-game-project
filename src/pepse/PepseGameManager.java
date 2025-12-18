package pepse;

import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.gui.ImageReader;
import danogl.gui.SoundReader;
import danogl.gui.UserInputListener;
import danogl.gui.WindowController;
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

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class PepseGameManager extends GameManager {

    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader,
                               UserInputListener inputListener, WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);

        //sky
        GameObject sky= Sky.create(windowController.getWindowDimensions());
        int skyLayer = Layer.BACKGROUND;
        gameObjects().addGameObject(sky, skyLayer);

        //terrain
        Terrain terrain= new Terrain(windowController.getWindowDimensions(), 0);
        List<Block> blockList = terrain.createInRange(0, (int)windowController.getWindowDimensions().x());

        for(Block block : blockList){
            gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);
        }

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

        gameObjects().addGameObject(energyTextObject, Layer.UI);

        Consumer<Float> updateEnergyUi =
                energy -> {energyTextRenderable.setString("Energy: " + energy.intValue() + "%");};

        //Avatar
        float x = windowController.getWindowDimensions().x() / 2; //half screen width.
        float groundY = terrain.groundHeightAt(x); //the ground height at point x

        Vector2 placement = new Vector2(x, groundY - Avatar.DIMENSIONS.y()
        );

        Avatar avatar = new Avatar(
                placement,
                inputListener,
                imageReader,
                updateEnergyUi
        );

        gameObjects().addGameObject(avatar, Layer.DEFAULT);

        //trees

        Flora flora = new Flora(terrain::getSnappedGroundHeightAt, placement);

        ArrayList<Tree> trees= flora.createInRange(0, (int)windowController.getWindowDimensions().x());

        for(Tree tree : trees){
            for(Block block : tree.trunk) {
                gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);
            }

            for(Block block : tree.leafs){
            gameObjects().addGameObject(block, Layer.BACKGROUND);
            }
        }

//        //tree test
//        Tree tree = new Tree(placement);
//        for(Block block : tree.trunk){
//            gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);
//        }
//
//        for(Block block : tree.leafs){
//            gameObjects().addGameObject(block, Layer.BACKGROUND);
//        }


    }

    public static void main(String[] args) {
        new PepseGameManager().run();
    }
}
