package me.falat.starklaunonline;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;

public class SplashScreenState extends State {
    private Texture splashTexture;
    private float fadeAnimationValue = 0.0f;
    private int fadeAnimationState = 0;
    StateManager stateManager;


    @Override
    public void onRender(StateManager stateManager, Batch batch) {
        if(fadeAnimationState == 0){
            fadeAnimationValue += 0.01f;

            if(fadeAnimationValue >= 2.0f){
                fadeAnimationState = 1;
                fadeAnimationValue = 1.0f;
            }
        }
        if(fadeAnimationState == 1){
            fadeAnimationValue -= 0.01f;

            if(fadeAnimationValue <= 0.0f){
                fadeAnimationValue = 0.0f;
                fadeAnimationState = 2;
                stateManager.setState(new StartMenuStage());
            }
        }

        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();

        batch.begin();
        batch.setColor(1, 1, 1, fadeAnimationValue);
        batch.draw(splashTexture, 0, 0, width, height);
        batch.end();
    }

    @Override
    public void onStart(StateManager stateManager) {
        this.stateManager = stateManager;
        this.splashTexture = new Texture("galaxyCompany.png");
    }

    @Override
    public void onPause(StateManager stateManager) {

    }

    @Override
    public void onResume(StateManager stateManager) {

    }

    @Override
    public void onDestroy(StateManager stateManager) {

    }
}
