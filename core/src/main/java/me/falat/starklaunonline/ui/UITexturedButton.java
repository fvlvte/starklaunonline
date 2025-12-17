package me.falat.starklaunonline.ui;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class UITexturedButton extends UIComponent {
    protected TextureRegion textureRegion;
    protected TextureRegion focusedTextureRegion;
    protected float screenScale;
    protected int screenX;
    protected int screenY;
    protected boolean isFocused = false;

    public UITexturedButton(Texture texture, float texX, float texY, float width, float height, int screenX, int screenY, float screenScale) {
        int realTexX = (int)(texture.getWidth() * texX);
        int realTexY = (int)(texture.getHeight() * texY);
        int realWidth = (int)(width * texture.getWidth());
        int realHeight = (int)(height * texture.getHeight());
        this.screenX = screenX;
        this.screenY = screenY;
        this.textureRegion = new TextureRegion(texture, realTexX, realTexY, realWidth, realHeight);
        this.screenScale = screenScale;
    }

    public void setFocusedTextureRegion(Texture texture, float texX, float texY, float width, float height) {
        int realTexX = (int)(texture.getWidth() * texX);
        int realTexY = (int)(texture.getHeight() * texY);
        int realWidth = (int)(width * texture.getWidth());
        int realHeight = (int)(height * texture.getHeight());
        this.focusedTextureRegion = new TextureRegion(texture, realTexX, realTexY, realWidth, realHeight);

    }

    @Override
    public void render(Batch batch) {
        batch.draw(isFocused ? focusedTextureRegion : textureRegion, this.screenX, this.screenY, this.textureRegion.getRegionWidth() * this.screenScale, this.textureRegion.getRegionHeight() * this.screenScale);
    }

    @Override
    public void update() {

    }

    @Override
    public void onPress() {
        this.onPress.run();
    }

    @Override
    public void onRelease() {

    }

    @Override
    public void onFocus() {
        this.isFocused = true;
    }

    @Override
    public void onBlur() {
        this.isFocused = false;
    }
}
