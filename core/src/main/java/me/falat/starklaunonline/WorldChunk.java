package me.falat.starklaunonline;

import java.io.Serializable;
import java.util.LinkedList;

public class WorldChunk {
    private int worldX;
    private int worldY;

    private LinkedList<Tile> layers = new LinkedList<>();

    public WorldChunk(int worldX, int worldY) {
        this.worldX = worldX;
        this.worldY = worldY;
    }

    public int getWorldX() {
        return worldX;
    }
    public int getWorldY() {
        return worldY;
    }

    public void setWorldX(int worldX) {
        this.worldX = worldX;
    }

    public void setWorldY(int worldY) {
        this.worldY = worldY;
    }

    public LinkedList<Tile> getLayers() {
        return layers;
    }

    public void addTile(Tile tile) {
        layers.add(tile);
    }

    public void removeLastTile() {
        if (layers.size() > 0) {
            layers.remove(layers.size() - 1);
        }
    }

    public void removeTile(Tile tile) {
        layers.remove(tile);
    }

    public String serialize() {
        StringBuilder sb = new StringBuilder();

        sb.append(layers.size());
        sb.append("\n");
        sb.append(worldX);
        sb.append("\n");
        sb.append(worldY);
        sb.append("\n");
        for (Tile tile : layers) {
            sb.append(tile.serialize());
            sb.append("\n");
        }

        return sb.toString();
    }

    static public WorldChunk deserialize(String s) {
        String[] split = s.split("\n");
        WorldChunk chunk = new WorldChunk(Integer.parseInt(split[1]), Integer.parseInt(split[2]));

        for(int x = 0; x < Integer.parseInt(split[0]); x++) {
            chunk.addTile(Tile.deserialize(split[x + 3]));
        }

        return chunk;
    }
}
