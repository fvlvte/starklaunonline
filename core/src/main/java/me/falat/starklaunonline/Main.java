package me.falat.starklaunonline;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Level level;
    private OrthographicCamera camera;
    private Viewport viewport;

    private StateManager stateManager = new StateManager();

    @Override
    public void create() {
        float width = 1920 / 2;
        float height = 1080 / 2;

        Gdx.graphics.setWindowedMode((int)width, (int)height);
        Gdx.graphics.setResizable(false);
        Gdx.graphics.setTitle("STAR KLAUN ONLINE");

        camera = new OrthographicCamera();
        viewport = new ScreenViewport(camera);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

        batch = new SpriteBatch();
        //level = new Level(batch);
        stateManager.setState(new SplashScreenState());
    }

    @Override
    public void render() {
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        ScreenUtils.clear(0, 0, 0, 1, true);
        this.stateManager.onRender(batch);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        batch.dispose();
    }
}
