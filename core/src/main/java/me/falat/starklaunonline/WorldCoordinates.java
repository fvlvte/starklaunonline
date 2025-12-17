package me.falat.starklaunonline;

public class WorldCoordinates {
    private float x;
    private float y;

    public WorldCoordinates() {
        x = 0;
        y = 0;
    }

    public WorldCoordinates(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public float getX() {
        return x;
    }

    public void setX(float x) {
        this.x = x;
    }

    public void setY(float y) {
        this.y = y;
    }

    public float getY() {
        return y;
    }
}
