package pepse.world.avatar;

import danogl.gui.rendering.AnimationRenderable;

/**
 * Represents the Idle state of the Avatar.
 * In this state, the avatar stands still on the ground and regenerates energy.
 * The avatar can transition to running or jumping if the appropriate inputs are detected
 * and sufficient energy is available.
 *
 * @author Shelly Revivo and Itamar Rahamim
 */
public class Idle implements State{
    private final Avatar avatar;
    private final AnimationRenderable animation;

    /**
     * Initializes the Idle state.
     *
     * @param avatar    The avatar object associated with this state.
     * @param animation The animation to render when the avatar is in this state.
     */
    public Idle(Avatar avatar, AnimationRenderable animation) {
        this.avatar = avatar;
        this.animation= animation;
    }

    /**
     * Actions to perform when entering the Idle state.
     * Sets the avatar's appearance to the idle animation and triggers a minor energy boost.
     */
    @Override
    public void onEnter() {

        //animation
        avatar.renderer().setRenderable(animation);
        avatar.addEnergy(1);

    }

    /**
     * Actions to perform when exiting the Idle state.
     * No specific cleanup is required.
     */
    @Override
    public void onExit() {

    }

    /**
     * Updates the logic for the Idle state every frame.
     * Regenerates energy continuously while resting.
     * Checks for user input to transition to Jump or Run states, provided
     * the avatar has enough energy to perform those actions.
     */
    @Override
    public void update() {

        if (avatar.isJumpPressedOnce() && avatar.getEnergy()>=20) {
            avatar.setState(avatar.getJumpState());
            return;
        }

        if ((avatar.isLeftPressed() || avatar.isRightPressed()) && avatar.getEnergy()>=2) {
            avatar.setState(avatar.getRunState());
            return;
        }
        avatar.addEnergy(1);
    }
}
