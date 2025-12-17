package me.falat.starklaunonline;

import com.badlogic.gdx.graphics.g2d.Batch;

public abstract class State {
    String getName() {
        return getClass().getSimpleName();
    }

    abstract void onRender(StateManager stateManager, Batch batch);
    abstract void onStart(StateManager stateManager);
    abstract void onPause(StateManager stateManager);
    abstract void onResume(StateManager stateManager);
    abstract void onDestroy(StateManager stateManager);
}
