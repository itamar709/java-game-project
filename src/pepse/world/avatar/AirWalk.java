package pepse.world.avatar;

import danogl.gui.rendering.AnimationRenderable;

/**
 * Represents the state of the Avatar when moving horizontally while in the air.
 * This state handles aerial movement, direction flipping, and transitions to
 * double-jumping or landing.
 *
 * @author Shelly Revivo and Itamar Rahamim
 */
public class AirWalk implements State{

    private final Avatar avatar;
    private final AnimationRenderable animation;

    /**
     * Initializes the AirWalk state.
     *
     * @param avatar    The avatar object associated with this state.
     * @param animation The animation to render when the avatar is in this state.
     */
    public AirWalk(Avatar avatar,  AnimationRenderable animation) {
        this.avatar = avatar;
        this.animation = animation;
    }

    /**
     * Actions to perform when entering the AirWalk state.
     * Updates the avatar's renderer to display the specific air-walking animation.
     */
    @Override
    public void onEnter() {
        avatar.renderer().setRenderable(animation);
    }

    /**
     * Actions to perform when exiting the AirWalk state.
     * Currently, no specific cleanup is required.
     */
    @Override
    public void onExit() {}

    /**
     * Updates the logic for the AirWalk state every frame.
     * Handles horizontal movement inputs, updates the visual direction (flipping),
     * and checks for transitions to DoubleJump (on space press) or Idle (on landing).
     */
    @Override
    public void update() {
        float xVel = 0;

        if (avatar.isLeftPressed()) {
            xVel -= Avatar.VELOCITY_X;
            avatar.renderer().setIsFlippedHorizontally(true);
        }
        if (avatar.isRightPressed()) {
            xVel += Avatar.VELOCITY_X;
            avatar.renderer().setIsFlippedHorizontally(false);
        }

        avatar.transform().setVelocityX(xVel);

        if (avatar.isJumpPressedOnce()) {
            avatar.setState(avatar.getDoubleJumpState());
            return;
        }

        if (avatar.getVelocity().y() == 0) {
            avatar.setState(avatar.getIdleState());
        }

    }
}
