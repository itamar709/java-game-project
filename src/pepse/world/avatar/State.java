package pepse.world.avatar;

public interface State {
    void onEnter();
    void onExit();
    void update();
}
