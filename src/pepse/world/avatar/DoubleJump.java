package pepse.world.avatar;

import danogl.gui.rendering.AnimationRenderable;

import static pepse.world.avatar.Avatar.VELOCITY_Y;

public class DoubleJump implements State{

    private Avatar avatar;
    private AnimationRenderable animation;

    public DoubleJump(Avatar avatar, AnimationRenderable animation) {
        this.avatar = avatar;
        this.animation = animation;
    }

    @Override
    public void onEnter() {
        avatar.renderer().setRenderable(animation);
        if (avatar.getEnergy() >= 50) {
            avatar.transform().setVelocityY(VELOCITY_Y);
            avatar.removeEnergy(50);
        }

    }

    @Override
    public void onExit() {

    }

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
