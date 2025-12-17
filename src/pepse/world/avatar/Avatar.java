package pepse.world.avatar;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.gui.ImageReader;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.AnimationRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import danogl.components.GameObjectPhysics;

import java.awt.event.KeyEvent;
import java.awt.image.ImageProducer;
import java.util.HashMap;
import java.util.function.Consumer;


public class Avatar extends GameObject {

    private static final float GRAVITY = 600;
    private final UserInputListener inputListener;
    public static final Vector2 DIMENSIONS = new Vector2(50, 80);
    public static final float VELOCITY_X = 400;
    public static final float VELOCITY_Y = -650;

    private State currentState;
    private ImageReader imageReader;
    private HashMap<String, AnimationRenderable> animation;

    private State idleState;
    private State runState;
    private State jumpState;

    private Consumer<Float> updateEnergyUi;
    public Float energy=100f;


    public Avatar(Vector2 topLeftCorner, UserInputListener inputListener, ImageReader imageReader,
                  Consumer<Float> UpdateEnergyUi) {
        super(topLeftCorner, DIMENSIONS, imageReader.readImage("assets/idle_0.png",
                true));

        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        transform().setAccelerationY(GRAVITY);
        this.inputListener = inputListener;
        this.imageReader = imageReader;
        this.updateEnergyUi = UpdateEnergyUi;

        this.animation = createAnimation();

        idleState = new Idle(this, this.animation.get("idle"));
        runState  = new Run(this, this.animation.get("run"));
        jumpState = new Jump(this, this.animation.get("jump"));

        setState(idleState);




    }

    public boolean isLeftPressed() {
        return inputListener.isKeyPressed(KeyEvent.VK_LEFT);
    }

    public boolean isRightPressed() {
        return inputListener.isKeyPressed(KeyEvent.VK_RIGHT);
    }

    public boolean isJumpPressed() {
        return inputListener.isKeyPressed(KeyEvent.VK_SPACE);
    }

    public State getIdleState() {
        return idleState;
    }

    public State getRunState() {
        return runState;
    }

    public State getJumpState() {
        return jumpState;
    }

    public void addEnergy(int amount) {
        energy = Math.min(100, energy + amount);
        updateEnergyUi.accept(energy);
    }

    public void removeEnergy(int amount) {
        energy = Math.min(100, energy - amount);
        updateEnergyUi.accept(energy);
    }



    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        currentState.update();
//        float xVel = 0;
//        if(inputListener.isKeyPressed(KeyEvent.VK_LEFT))
//            xVel -= VELOCITY_X;
//        if(inputListener.isKeyPressed(KeyEvent.VK_RIGHT))
//            xVel += VELOCITY_X;
//        transform().setVelocityX(xVel);
//        if(inputListener.isKeyPressed(KeyEvent.VK_SPACE) && getVelocity().y() == 0)
//            transform().setVelocityY(VELOCITY_Y);
    }

    private HashMap<String, AnimationRenderable>createAnimation(){

        HashMap<String, AnimationRenderable> map = new HashMap<>();

        Renderable[] frames = new Renderable[] {
                imageReader.readImage("assets/idle_0.png", true),
                imageReader.readImage("assets/idle_1.png", true),
                imageReader.readImage("assets/idle_2.png", true),
                imageReader.readImage("assets/idle_3.png", true)
        };
        map.put("idle",new  AnimationRenderable(frames, 0.2f));

        Renderable[] frames01 = new Renderable[] {
                imageReader.readImage("assets/jump_0.png", true),
                imageReader.readImage("assets/jump_1.png", true),
                imageReader.readImage("assets/jump_2.png", true),
                imageReader.readImage("assets/jump_3.png", true)
        };

        map.put("jump",new  AnimationRenderable(frames01, 0.2f));

        Renderable[] frames02 = new Renderable[] {
                imageReader.readImage("assets/run_0.png", true),
                imageReader.readImage("assets/run_1.png", true),
                imageReader.readImage("assets/run_2.png", true),
                imageReader.readImage("assets/run_3.png", true),
                imageReader.readImage("assets/run_4.png", true),
                imageReader.readImage("assets/run_5.png", true)

        };
        map.put("run",new  AnimationRenderable(frames02, 0.2f));

        return map;

    }

    public void setState(State state) {
        if (currentState != null) {
            currentState.onExit();
        }

        currentState = state;
        currentState.onEnter();
    }

}
