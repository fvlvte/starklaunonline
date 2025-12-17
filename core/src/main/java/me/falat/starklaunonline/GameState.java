package me.falat.starklaunonline;

import com.badlogic.gdx.graphics.g2d.Batch;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class GameState extends State {
    Level level = null;

    @Override
    void onRender(StateManager stateManager, Batch batch) {
        batch.begin();
        level.renderWorld(batch);
        batch.end();
    }

    @Override
    void onStart(StateManager stateManager) {
        //level = new Level();
        try {
            File file = new File("level1.level");
            if (!file.exists()) {
                level =  new Level();
            }
            else {
                String text = new String(Files.readAllBytes(Paths.get("level1.level")), StandardCharsets.UTF_8);
                level = Level.deserialize(text);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    void onPause(StateManager stateManager) {

    }

    @Override
    void onResume(StateManager stateManager) {

    }

    @Override
    void onDestroy(StateManager stateManager) {

    }
}
