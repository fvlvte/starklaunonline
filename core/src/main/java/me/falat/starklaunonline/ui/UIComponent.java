package me.falat.starklaunonline.ui;

import com.badlogic.gdx.graphics.g2d.Batch;

public abstract class UIComponent {
    protected UIComponent nextFocusUp;
    protected UIComponent nextFocusDown;

    protected Runnable onPress;

    public void setOnPress(Runnable onPress) {
        this.onPress = onPress;
    }

    public void setNextFocusUp(UIComponent component) {
        this.nextFocusUp = component;
    }
    public void setNextFocusDown(UIComponent component) {
        this.nextFocusDown = component;
    }

    public abstract void render(Batch batch);
    public abstract void update();
    public void onPress() {
        if (onPress != null) {
            onPress.run();
        }
    }
    public abstract void onRelease();
    public abstract void onFocus();
    public abstract void onBlur();
}
