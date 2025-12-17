package me.falat.starklaunonline;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import me.falat.starklaunonline.ui.UIManager;
import me.falat.starklaunonline.ui.UITexturedButton;

public class StartMenuStage extends State{
    private Texture splashTexture;
    private Texture buttonsTexture;

    private final int BUTTON_WIDTH = 1072;
    private final int BUTTON_HEIGHT = 391;

    private final int BUTTON_PADDING = 32;

    private float fadeAnimationValue = 0.0f;
    private int fadeAnimationState = 0;

    UITexturedButton playButton;
    UITexturedButton quitButton;

    private UIManager uiManager = new UIManager();


    @Override
    public void onRender(StateManager stateManager, Batch batch) {
        if(fadeAnimationState == 0){
            fadeAnimationValue += 0.01f;

            if(fadeAnimationValue >= 2.0f){
                fadeAnimationState = 1;
                fadeAnimationValue = 2.0f;
            }
        }

        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();

        batch.begin();
        batch.setColor(1, 1, 1, fadeAnimationValue);
        batch.draw(splashTexture, 0, 0, width, height);

        batch.setColor(1, 1, 1, fadeAnimationValue - 1.0f);

        this.uiManager.render(batch);

        batch.end();
    }

    private void onFocusUpdate() {

    }

    @Override
    public void onStart(StateManager stateManager) {
        Gdx.input.setInputProcessor(uiManager);
        this.splashTexture = new Texture("mainMenu.png");
        this.buttonsTexture = new Texture("przyciskiwyciski.png");

        playButton = new UITexturedButton(buttonsTexture, 0.0f, 0.0f, (float) BUTTON_WIDTH / buttonsTexture.getWidth(), (float) BUTTON_HEIGHT / buttonsTexture.getHeight(),  (int) ((float) Gdx.graphics.getWidth() / 2 - (float) BUTTON_WIDTH * 0.2 / 2), (int) ((float) Gdx.graphics.getHeight() / 2 - BUTTON_HEIGHT * 0.2), 0.2f);
        playButton.setFocusedTextureRegion(buttonsTexture, 1282.f / buttonsTexture.getWidth(), 0.0f, (float) BUTTON_WIDTH / buttonsTexture.getWidth(), (float) BUTTON_HEIGHT / buttonsTexture.getHeight());
        playButton.setOnPress(() -> {
            stateManager.setState(new GameState());
        });
        uiManager.focusComponent(playButton);

        this.uiManager.addComponent("PLAYBTN", playButton);

        quitButton = new UITexturedButton(buttonsTexture, 0.0f,  884.f / buttonsTexture.getWidth(), (float) BUTTON_WIDTH / buttonsTexture.getWidth(), (float) BUTTON_HEIGHT / buttonsTexture.getHeight(),  (int) ((float) Gdx.graphics.getWidth() / 2 - (float) BUTTON_WIDTH * 0.2 / 2), (int) ((float) Gdx.graphics.getHeight() / 2 - BUTTON_HEIGHT * 0.2 - BUTTON_HEIGHT * 0.2 - BUTTON_PADDING), 0.2f);
        quitButton.setFocusedTextureRegion(buttonsTexture, 1282.f / buttonsTexture.getWidth(), 884.f / buttonsTexture.getWidth(), (float) BUTTON_WIDTH / buttonsTexture.getWidth(), (float) BUTTON_HEIGHT / buttonsTexture.getHeight());

        playButton.setNextFocusDown(quitButton);
        quitButton.setNextFocusUp(playButton);
        this.uiManager.addComponent("QUITBTN", quitButton);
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
