package pepse.world.avatar;

/**
 * Defines the contract for a state in the Avatar's state machine.
 * This interface is part of the State Design Pattern, allowing the Avatar to delegate
 * its behavior (animation, physics, input handling) to the current active state object.
 *
 * @author Shelly Revivo and Itamar Rahamim
 */
public interface State {

    /**
     * Actions to perform when entering this state.
     * This method is called once when transitioning into the state. It is typically used
     * to set the avatar's visual appearance (animation) or apply immediate physical forces.
     */
    void onEnter();



    /**
     * Updates the logic associated with this state.
     * This method is called every frame (delegated from the Avatar's update loop).
     * It handles continuous behavior such as movement processing, energy management,
     * and checking conditions for transitioning to other states.
     */
    void update();
}
