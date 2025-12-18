package pepse.world.avatar;

import danogl.gui.rendering.AnimationRenderable;

public class AirWalk implements State{

    private Avatar avatar;
    private AnimationRenderable animation;

    public AirWalk(Avatar avatar,  AnimationRenderable animation) {
        this.avatar = avatar;
        this.animation = animation;
    }

    @Override
    public void onEnter() {
        avatar.renderer().setRenderable(animation);
    }

    @Override
    public void onExit() {

    }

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
