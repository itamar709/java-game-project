package pepse.world.avatar;

import danogl.gui.rendering.AnimationRenderable;

public class Run implements State{

    private final Avatar avatar;
    private final AnimationRenderable animation;

    public Run(Avatar avatar, AnimationRenderable animation) {
        this.avatar = avatar;
        this.animation= animation;
    }

    @Override
    public void onEnter() {
        avatar.renderer().setRenderable(animation);
        avatar.removeEnergy(2);
    }

    @Override
    public void onExit() {

    }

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
