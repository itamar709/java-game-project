package pepse.world.avatar;

import danogl.gui.rendering.AnimationRenderable;

import static pepse.world.avatar.Avatar.VELOCITY_Y;

/**
 * Represents the Jump state of the Avatar.
 * This state handles the initial vertical movement when jumping from the ground.
 * It consumes energy upon entry and allows transitioning to aerial movement,
 * double jumping, or landing.
 *
 * @author Shelly Revivo and Itamar Rahamim
 */
public class Jump implements State{

    private final Avatar avatar;
    private final AnimationRenderable animation;

    /**
     * Initializes the Jump state.
     *
     * @param avatar    The avatar object associated with this state.
     * @param animation The animation to render when the avatar is jumping.
     */
    public Jump(Avatar avatar, AnimationRenderable animation) {
        this.avatar = avatar;
        this.animation= animation;
    }

    /**
     * Actions to perform when entering the Jump state.
     * Sets the jump animation, applies the initial vertical velocity to launch the avatar,
     * and deducts the energy cost for a single jump.
     */
    @Override
    public void onEnter() {
        avatar.renderer().setRenderable(animation);
        avatar.transform().setVelocityY(VELOCITY_Y);
        avatar.removeEnergy(20);

    }

    /**
     * Actions to perform when exiting the Jump state.
     * No specific cleanup is required.
     */
    @Override
    public void onExit() {}

    /**
     * Updates the logic for the Jump state every frame.
     * Checks for:
     * 1. Horizontal movement input to transition to AirWalk.
     * 2. Additional jump input (with sufficient energy) to transition to DoubleJump.
     * 3. Landing (vertical velocity reaches zero) to transition back to Idle.
     */
    @Override
    public void update() {

        //avatar.transform().setVelocityY(VELOCITY_Y);

        if (avatar.isLeftPressed() || avatar.isRightPressed()) {
            avatar.setState(avatar.getAirWalkState());
        }

        if (avatar.isJumpPressedOnce() && avatar.getEnergy()>=50) {
            avatar.setState(avatar.getDoubleJumpState());
        }

        else if(avatar.getVelocity().y()==0){
            avatar.setState(avatar.getIdleState());
        }


    }
}
