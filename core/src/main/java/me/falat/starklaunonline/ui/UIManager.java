package me.falat.starklaunonline.ui;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.g2d.Batch;

import java.util.HashMap;

public class UIManager implements InputProcessor {
    private HashMap<String, UIComponent> components = new HashMap<>();
    private UIComponent focusedComponent;

    public UIManager() {}

    public void addComponent(String name, UIComponent component) {
        this.components.put(name, component);
    }

    public void removeComponent(String name) {
        this.components.remove(name);
    }

    public void focusComponent(UIComponent component) {
        if(component == null) {
            return;
        }

        if(focusedComponent != null) {
            focusedComponent.onBlur();
        }
        focusedComponent = component;
        focusedComponent.onFocus();
    }

    public void render(Batch batch) {
        for (UIComponent component : components.values()) {
            component.render(batch);
        }
    }

    @Override
    public boolean keyDown(int keycode) {
        if(keycode == Input.Keys.DOWN) {
            this.focusComponent(focusedComponent.nextFocusDown);
        }
        else if(keycode == Input.Keys.ENTER) {
            this.focusedComponent.onPress();
        }
        else if(keycode == Input.Keys.UP) {
            this.focusComponent(focusedComponent.nextFocusUp);
        }
        return false;
    }

    @Override
    public boolean keyUp(int keycode) {
        return false;
    }

    @Override
    public boolean keyTyped(char character) {
        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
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
