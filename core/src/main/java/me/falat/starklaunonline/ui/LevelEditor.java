package me.falat.starklaunonline.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import me.falat.starklaunonline.Level;
import me.falat.starklaunonline.Tile;
import me.falat.starklaunonline.TileSet;
import me.falat.starklaunonline.WorldChunk;


import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;

public class LevelEditor extends UIComponent implements InputProcessor {
    enum EditorMode {
        PAINT,
        ERASE
    }

    boolean hideTileMap = false;
    EditorMode mode = EditorMode.PAINT;

    Texture levelTileset;
    TileSet tileSet;
    int selectedX = 0;
    int selectedY = 0;

    BitmapFont font = new BitmapFont();




    HashMap<Integer, HashMap<Integer, TextureRegion>> tiles = new HashMap<>();
    Level level;

    public LevelEditor(String levelName, Level level) {
        Gdx.input.setInputProcessor(this);
        levelTileset = new Texture(levelName + ".set1.png");
        tileSet = TileSet.getTileSet(levelName + ".set1.png");
        this.level = level;

        for (int x = 0; x < levelTileset.getWidth(); x++) {
            for (int y = 0; y < levelTileset.getHeight(); y++) {
                if (!tiles.containsKey(x)) {
                    tiles.put(x, new HashMap<>());
                }

                tiles.get(x).put(y, new TextureRegion(levelTileset, x * 64, y * 64, 64, 64));
            }
        }

    }

    public void onChange() {
        String serializedLevel = level.serialize();

        try {
            FileWriter fw = new FileWriter("level1.level");
            fw.write(serializedLevel);
            fw.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void render(Batch batch) {
        if(!this.hideTileMap) {
            for(int x = 0; x < levelTileset.getWidth() / 64; x++) {
                for(int y = 0; y < levelTileset.getHeight() / 64; y++) {
                    if(x == selectedX && y == selectedY) {
                        batch.setColor(1.0f, 1.0f, 1.0f, 0.7f);
                    }
                    else {
                        batch.setColor(1.0f, 1.0f, 1.0f, 0.3f);
                    }

                    TextureRegion textureRegion = tiles.get(x).get(y);

                    batch.draw(textureRegion, x * 64, Gdx.graphics.getHeight() - 64 * (y + 1), 64, 64);
                }
            }
            batch.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            font.draw(batch, "KLAUN STAR ONLINE\nZMIANA PENDZLA: strzaki\nTRYB RYSOWANIA: P\nTRYB GUMKI: X\nUKRYJ/POKAZ PALETE: H", 30, 120);
        }
    }

    @Override
    public void update() {

    }

    @Override
    public void onRelease() {

    }

    @Override
    public void onFocus() {

    }

    @Override
    public void onBlur() {

    }

    @Override
    public boolean keyDown(int keycode) {
        if(hideTileMap) {
            return level.keyDown(keycode);
        }
        if (keycode == Input.Keys.UP) {
            if(selectedY > 0) {
                selectedY--;
            }
        }
        else if (keycode == Input.Keys.DOWN) {
            if(selectedY < levelTileset.getHeight() - 64) {
                selectedY++;
            }
        }
        else if (keycode == Input.Keys.LEFT) {
            if(selectedX > 0) {
                selectedX--;
            }
        }
        else if (keycode == Input.Keys.RIGHT) {
            if(selectedX < levelTileset.getWidth() - 64) {
                selectedX++;
            }
        }
        else if (keycode == Input.Keys.P) {
            mode = EditorMode.PAINT;
        }
        else if (keycode == Input.Keys.X) {
            mode = EditorMode.ERASE;
        }
        else if (keycode == Input.Keys.H) {
            this.hideTileMap = !this.hideTileMap;
        }
        else if (keycode == Input.Keys.W) {
            level.setViewportY(level.getViewportY() + 64);
        }
        else if (keycode == Input.Keys.S) {
            level.setViewportY(level.getViewportY() - 64);
        }
        else if (keycode == Input.Keys.A) {
            level.setViewportX(level.getViewportX() - 64);
        }
        else if (keycode == Input.Keys.D) {
            level.setViewportX(level.getViewportX() + 64);
        }
        return false;
    }

    @Override
    public boolean keyUp(int keycode) {
        if(hideTileMap) {
            return level.keyUp(keycode);
        }
        return false;
    }

    @Override
    public boolean keyTyped(char character) {
        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        int viewportX = (int)level.getViewportX();
        int viewportY = (int)level.getViewportY();

        int worldX = screenX + viewportX;
        int worldY = Gdx.graphics.getHeight() - screenY + viewportY;

        double tileX = Math.floor(worldX / 64.0d);
        double tileY = Math.floor(worldY / 64.0d);


        WorldChunk wc = this.level.getWorldChunk((int)tileX, (int)tileY);
        boolean isNewChunk = false;

        if (wc == null) {
            wc = new WorldChunk((int)tileX * 64, (int)tileY * 64);
            isNewChunk = true;
        }

        if(EditorMode.PAINT == mode) {
            wc.addTile(new Tile(selectedX, selectedY, tileSet));
        }
        else if (EditorMode.ERASE == mode) {
            wc.removeLastTile();
        }

        if(isNewChunk) {
            this.level.setWorldChunk(wc, (int)tileX, (int)tileY);
        }

        this.onChange();

        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        return false;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        return false;
    }
}
