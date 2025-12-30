package pepse.world.avatar;

import danogl.gui.rendering.AnimationRenderable;
import static pepse.world.avatar.Avatar.VELOCITY_Y;

/**
 * Represents the Double Jump state of the Avatar.
 * This state is entered when the player triggers a second jump while already in the air.
 * It consumes a significant amount of energy to apply additional vertical velocity.
 *
 * @author Shelly Revivo and Itamar Rahamim
 */
public class DoubleJump implements State{

    private final Avatar avatar;
    private final AnimationRenderable animation;

    /**
     * Initializes the DoubleJump state.
     *
     * @param avatar    The avatar object associated with this state.
     * @param animation The animation to render during the double jump.
     */
    public DoubleJump(Avatar avatar, AnimationRenderable animation) {
        this.avatar = avatar;
        this.animation = animation;
    }

    /**
     * Actions to perform when entering the DoubleJump state.
     * Checks if the avatar has sufficient energy (50 units). If so, it applies vertical
     * velocity to execute the jump and consumes the energy.
     * Also updates the avatar's animation.
     */
    @Override
    public void onEnter() {
        avatar.renderer().setRenderable(animation);
        if (avatar.getEnergy() >= 50) {
            avatar.transform().setVelocityY(VELOCITY_Y);
            avatar.removeEnergy(50);
        }

    }

    /**
     * Actions to perform when exiting the DoubleJump state.
     * No specific cleanup is required.
     */
    @Override
    public void onExit() {}

    /**
     * Updates the logic for the DoubleJump state every frame.
     * Checks for horizontal movement inputs to transition to DoubleAirWalk.
     * Checks if vertical velocity is zero to detect landing and transition to Idle.
     */
    @Override
    public void update() {

        if (avatar.isLeftPressed() || avatar.isRightPressed()) {
            avatar.setState(avatar.getDoubleAirWalkState());
        }

        else if(avatar.getVelocity().y()==0){
            avatar.setState(avatar.getIdleState());
        }

    }
}
