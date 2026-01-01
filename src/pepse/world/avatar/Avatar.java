package pepse.world.avatar;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.ImageReader;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.AnimationRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.function.Consumer;

/**
 * Represents the user-controlled Avatar character in the game.
 * The Avatar has energy, can move, jump, and interacts with game objects like fruits.
 * It manages its own state (Idle, Run, Jump, etc.) and animations.
 *
 * @author Shelly Revivo and Itamar Rahamim
 */
public class Avatar extends GameObject {

    /**
     * The avatar's fixed size (width, height) in world units (pixels).
     * Used when creating the Avatar GameObject to define its collision box and rendering dimensions.
     */
    public static final Vector2 DIMENSIONS = new Vector2(45, 75);
    /**
     * The avatar's horizontal movement speed (pixels per second).
     * Positive values move the avatar to the right; moving left is typically achieved by using -VELOCITY_X.
     */
    public static final float VELOCITY_X = 400;
    /**
     * The avatar's initial vertical jump speed (pixels per second).
     * Note: this value is negative because the Y-axis is inverted in the game world (up is negative).
     */
    public static final float VELOCITY_Y = -650;

    private static final float GRAVITY = 600;
    private final UserInputListener inputListener;
    private State currentState;
    private final ImageReader imageReader;
    private final HashMap<String, AnimationRenderable> animation;

    // States
    private final State idleState;
    private final State runState;
    private final State jumpState;
    private final State doubleJumpState;
    private final State airWalkState;
    private final State doubleAirWalkState;

    // Energy and Interactions
    private final Consumer<Float> updateEnergyUi;
    private Float energy=100f;
    private boolean wasJumpPressed = false;
    Consumer<GameObject> onFruitEaten;


    /**
     * Constructs a new Avatar instance.
     * Initializes the physics, animations, states, and listeners.
     *
     * @param topLeftCorner   The initial position of the avatar (top-left corner).
     * @param inputListener   Listener for reading user keyboard input.
     * @param imageReader     Reader for loading avatar images and animations.
     * @param UpdateEnergyUi  Callback to update the energy display in the UI.
     * @param onFruitEaten    Callback to handle logic when a fruit is eaten.
     */
    public Avatar(Vector2 topLeftCorner, UserInputListener inputListener, ImageReader imageReader,
                  Consumer<Float> UpdateEnergyUi, Consumer<GameObject> onFruitEaten) {
        super(topLeftCorner, DIMENSIONS, imageReader.readImage("assets/idle_0.png",
                true));

        // Physics configuration
        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        transform().setAccelerationY(GRAVITY);
        this.inputListener = inputListener;
        this.imageReader = imageReader;
        this.updateEnergyUi = UpdateEnergyUi;
        this.onFruitEaten = onFruitEaten;

        this.animation = createAnimation();

        // Initialize states
        idleState = new Idle(this, this.animation.get("idle"));
        runState  = new Run(this, this.animation.get("run"));
        jumpState = new Jump(this, this.animation.get("jump"));
        doubleJumpState = new DoubleJump(this, this.animation.get("jump") );
        airWalkState = new AirWalk(this, this.animation.get("run"));
        doubleAirWalkState = new DoubleAirWalk(this, this.animation.get("run"));

        setState(idleState);
    }

    /**
     * Checks if the left arrow key is currently pressed.
     *
     * @return True if the left key is pressed, false otherwise.
     */
    public boolean isLeftPressed() {
        return inputListener.isKeyPressed(KeyEvent.VK_LEFT);
    }

    /**
     * Checks if the right arrow key is currently pressed.
     *
     * @return True if the right key is pressed, false otherwise.
     */
    public boolean isRightPressed() {
        return inputListener.isKeyPressed(KeyEvent.VK_RIGHT);
    }

    /**
     * Checks if the jump key (Space) was pressed in the current frame.
     * This method ensures that holding the key does not trigger continuous jumping.
     *
     * @return True if the space key was just pressed, false otherwise.
     */
    public boolean isJumpPressedOnce() {
        boolean isPressedNow = inputListener.isKeyPressed(KeyEvent.VK_SPACE);

        boolean pressedThisFrame = isPressedNow && !wasJumpPressed;

        wasJumpPressed = isPressedNow;

        return pressedThisFrame;
    }

    /**
     * Returns the Idle state of the avatar.
     *
     * @return The Idle state object.
     */
    public State getIdleState() {
        return idleState;
    }

    /**
     * Returns the Run state of the avatar.
     *
     * @return The Run state object.
     */
    public State getRunState() {
        return runState;
    }

    /**
     * Returns the Jump state of the avatar.
     *
     * @return The Jump state object.
     */
    public State getJumpState() {
        return jumpState;
    }

    /**
     * Returns the Double Jump state of the avatar.
     *
     * @return The Double Jump state object.
     */
    public State getDoubleJumpState() {return doubleJumpState;}

    /**
     * Returns the Air Walk state of the avatar.
     *
     * @return The Air Walk state object.
     */
    public State getAirWalkState() {return airWalkState;}

    /**
     * Returns the Double Air Walk state of the avatar.
     *
     * @return The Double Air Walk state object.
     */
    public State getDoubleAirWalkState() {return doubleAirWalkState;}

    /**
     * Returns the current energy level of the avatar.
     *
     * @return The energy value (between 0 and 100).
     */
    public Float getEnergy() {return energy;}

    /**
     * Adds energy to the avatar.
     * The total energy is capped at 100.
     *
     * @param amount The amount of energy to add.
     */
    public void addEnergy(int amount) {
        energy = Math.min(100, energy + amount);
        updateEnergyUi.accept(energy);
    }

    /**
     * Removes energy from the avatar.
     *
     * @param amount The amount of energy to remove.
     */
    public void removeEnergy(int amount) {
        energy = Math.min(100, energy - amount);
        updateEnergyUi.accept(energy);
    }

    /**
     * Handles collisions with other game objects.
     * Specific behavior is defined for interactions with fruits.
     *
     * @param other     The other GameObject involved in the collision.
     * @param collision The collision data.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);

        // Handle fruit consumption
        if (other.getTag().equals("fruit")) {
            this.addEnergy(10);
            onFruitEaten.accept(other);
        }
    }

    /**
     * Updates the avatar's logic every frame.
     * Handles physics limits and delegates updates to the current state.
     *
     * @param deltaTime The time elapsed since the last frame.
     */
    @Override
    public void update(float deltaTime) {
        if (getVelocity().y() > 500) {
            setVelocity(new Vector2(getVelocity().x(), 500));
        }
        super.update(deltaTime);
        currentState.update();
    }

    /**
     * Transitions the avatar to a new state.
     * Exits the current state and enters the new one.
     *
     * @param state The new state to transition to.
     */
    public void setState(State state) {
//        if (currentState != null) {
//            currentState.onExit();
//        }

        currentState = state;
        currentState.onEnter();
    }

    // Helper method to load and organize all avatar animations.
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
}
