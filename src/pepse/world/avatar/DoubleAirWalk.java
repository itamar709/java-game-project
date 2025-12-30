package pepse.world.avatar;

import danogl.gui.rendering.AnimationRenderable;

/**
 * Represents the state of the Avatar when moving horizontally in the air after a double jump.
 * In this state, the avatar can move sideways but cannot jump again until landing.
 *
 * @author Shelly Revivo and Itamar Rahamim
 */
public class DoubleAirWalk implements State{

    private final Avatar avatar;
    private final AnimationRenderable animation;

    /**
     * Initializes the DoubleAirWalk state.
     *
     * @param avatar    The avatar object associated with this state.
     * @param animation The animation to render when the avatar is in this state.
     */
    public DoubleAirWalk(Avatar avatar, AnimationRenderable animation) {
        this.avatar = avatar;
        this.animation = animation;
    }

    /**
     * Actions to perform when entering the DoubleAirWalk state.
     * Updates the avatar's renderer to the appropriate animation.
     */
    @Override
    public void onEnter() {
        avatar.renderer().setRenderable(animation);
    }

    /**
     * Actions to perform when exiting the DoubleAirWalk state.
     * No specific cleanup is required for this state.
     */
    @Override
    public void onExit() {}

    /**
     * Updates the logic for the DoubleAirWalk state every frame.
     * Handles horizontal movement and direction flipping.
     * Checks for collision with the ground (velocity y == 0) to transition back to the Idle state.
     * Note: Jumping is disabled in this state.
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

        if (avatar.getVelocity().y() == 0) {
            avatar.setState(avatar.getIdleState());
        }
    }
}
