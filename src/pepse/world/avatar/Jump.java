package pepse.world.avatar;

import danogl.gui.rendering.AnimationRenderable;

import static pepse.world.avatar.Avatar.VELOCITY_Y;

public class Jump implements State{

    private final Avatar avatar;
    private final AnimationRenderable animation;

    public Jump(Avatar avatar, AnimationRenderable animation) {
        this.avatar = avatar;
        this.animation= animation;
    }

    @Override
    public void onEnter() {
        avatar.renderer().setRenderable(animation);
        avatar.transform().setVelocityY(VELOCITY_Y);
        avatar.removeEnergy(20);

    }

    @Override
    public void onExit() {

    }

    @Override
    public void update() {

        //avatar.transform().setVelocityY(VELOCITY_Y);

        if (avatar.isLeftPressed() || avatar.isRightPressed()) {
            avatar.setState(avatar.getRunState());
        }

        if (avatar.isJumpPressed()) {
            avatar.removeEnergy(1);
            System.out.println(avatar.energy);

        }

        else{
            avatar.setState(avatar.getIdleState());
        }


    }
}
