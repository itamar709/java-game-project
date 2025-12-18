package pepse.world.avatar;

import danogl.gui.rendering.AnimationRenderable;

public class Idle implements State{
    private final Avatar avatar;
    private final AnimationRenderable animation;

    public Idle(Avatar avatar, AnimationRenderable animation) {
        this.avatar = avatar;
        this.animation= animation;
    }

    @Override
    public void onEnter() {

        //animation
        avatar.renderer().setRenderable(animation);
        avatar.addEnergy(1);

    }

    @Override
    public void onExit() {

    }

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
