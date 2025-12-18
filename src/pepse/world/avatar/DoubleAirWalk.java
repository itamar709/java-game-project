package pepse.world.avatar;

import danogl.gui.rendering.AnimationRenderable;

public class DoubleAirWalk implements State{

    Avatar avatar;
    AnimationRenderable animation;

    public DoubleAirWalk(Avatar avatar, AnimationRenderable animation) {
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

        if (avatar.getVelocity().y() == 0) {
            avatar.setState(avatar.getIdleState());
        }

    }
}
