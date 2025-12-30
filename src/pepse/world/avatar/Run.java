package pepse.world.avatar;

import danogl.gui.rendering.AnimationRenderable;

/**
 * Represents the Run state of the Avatar.
 * In this state, the avatar moves horizontally along the ground.
 * Running requires and consumes energy continuously. If the avatar runs out of energy
 * or stops moving, it transitions back to the Idle state.
 *
 * @author Shelly Revivo and Itamar Rahamim
 */
public class Run implements State{

    private final Avatar avatar;
    private final AnimationRenderable animation;

    /**
     * Initializes the Run state.
     *
     * @param avatar    The avatar object associated with this state.
     * @param animation The animation to render when the avatar is running.
     */
    public Run(Avatar avatar, AnimationRenderable animation) {
        this.avatar = avatar;
        this.animation= animation;
    }

    /**
     * Actions to perform when entering the Run state.
     * Sets the avatar's appearance to the running animation and applies an initial
     * energy deduction for starting the run.
     */
    @Override
    public void onEnter() {
        avatar.renderer().setRenderable(animation);
        avatar.removeEnergy(2);
    }

    /**
     * Actions to perform when exiting the Run state.
     * No specific cleanup is required.
     */
    @Override
    public void onExit() {}

    /**
     * Updates the logic for the Run state every frame.
     * Handles:
     * 1. Horizontal movement based on input (Left/Right) and energy availability.
     * 2. Updating the visual direction (flipping the image).
     * 3. Continuous energy deduction while moving.
     * 4. Transitions to Jump (if input received) or Idle (if movement stops or energy runs out).
     */
    @Override
    public void update() {

        float xVel = 0;

        if (avatar.isLeftPressed() && avatar.getEnergy()>=2) {
            xVel -= Avatar.VELOCITY_X;
            avatar.renderer().setIsFlippedHorizontally(true);
            avatar.removeEnergy(2);
        }
        if (avatar.isRightPressed() && avatar.getEnergy()>=2) {
            xVel += Avatar.VELOCITY_X;
            avatar.renderer().setIsFlippedHorizontally(false);
            avatar.removeEnergy(2);
        }

        avatar.transform().setVelocityX(xVel);

        if (avatar.isJumpPressedOnce() && avatar.getEnergy()>=20) {
            avatar.setState(avatar.getJumpState());
            return;
        }

        if (xVel == 0) {
            avatar.setState(avatar.getIdleState());
        }
    }
}
