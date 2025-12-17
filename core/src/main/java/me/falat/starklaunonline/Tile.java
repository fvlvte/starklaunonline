package me.falat.starklaunonline;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;

import java.util.LinkedList;

public class Tile {
    public static final int TILE_SIZE = 64;

    protected LinkedList<Vector2> frames = new LinkedList<>();

    protected TileSet tileSet;
    
    // Cached collision mask
    private CollisionMask collisionMask;

    public Tile(int x, int y, TileSet tileSet) {
        this.tileSet = tileSet;
        frames.add(new Vector2(x, y));
    }

    public float getX() {
        assert frames.peekFirst() != null;
        return frames.peekFirst().x;
    }

    public float getY() {
        assert frames.peekFirst() != null;
        return frames.peekFirst().y;
    }
    
    public TileSet getTileSet() {
        return tileSet;
    }
    
    /**
     * Get the collision mask for this tile (lazy loaded and cached).
     */
    public CollisionMask getCollisionMask() {
        if (collisionMask == null) {
            collisionMask = tileSet.getCollisionMask((int) getX(), (int) getY());
        }
        return collisionMask;
    }
    
    /**
     * Check if this tile collides with an entity hitbox.
     * @param entityX Entity X position in tile units
     * @param entityY Entity Y position in tile units  
     * @param entityW Entity width in tile units
     * @param entityH Entity height in tile units
     * @param tileWorldX This tile's X position in tile units
     * @param tileWorldY This tile's Y position in tile units
     * @return true if collision detected
     */
    public boolean collidesWithEntity(float entityX, float entityY, float entityW, float entityH,
                                       int tileWorldX, int tileWorldY) {
        // Calculate the overlap region between entity and this tile (in tile units)
        float overlapLeft = Math.max(entityX, tileWorldX);
        float overlapRight = Math.min(entityX + entityW, tileWorldX + 1);
        float overlapBottom = Math.max(entityY, tileWorldY);
        float overlapTop = Math.min(entityY + entityH, tileWorldY + 1);
        
        // No overlap at all
        if (overlapLeft >= overlapRight || overlapBottom >= overlapTop) {
            return false;
        }
        
        // If tileset uses fallback collision, just return true (solid tile)
        if (tileSet.usesFallbackCollision()) {
            return true;
        }
        
        CollisionMask mask = getCollisionMask();
        
        // If mask is empty, no collision with this tile
        if (mask.isEmpty()) {
            return false;
        }
        
        // Convert overlap to pixel coordinates relative to this tile (0 to TILE_SIZE)
        int pixelLeft = (int) ((overlapLeft - tileWorldX) * TILE_SIZE);
        int pixelRight = (int) Math.ceil((overlapRight - tileWorldX) * TILE_SIZE);
        int pixelBottom = (int) ((overlapBottom - tileWorldY) * TILE_SIZE);
        int pixelTop = (int) Math.ceil((overlapTop - tileWorldY) * TILE_SIZE);
        
        // Clamp to tile bounds
        pixelLeft = Math.max(0, Math.min(TILE_SIZE - 1, pixelLeft));
        pixelRight = Math.max(0, Math.min(TILE_SIZE, pixelRight));
        pixelBottom = Math.max(0, Math.min(TILE_SIZE - 1, pixelBottom));
        pixelTop = Math.max(0, Math.min(TILE_SIZE, pixelTop));
        
        // Check each pixel in the overlap region
        for (int px = pixelLeft; px < pixelRight; px++) {
            for (int py = pixelBottom; py < pixelTop; py++) {
                if (mask.isSolidAt(px, py)) {
                    return true;
                }
            }
        }
        
        return false;
    }
    
    /**
     * Find the ground height (highest solid Y) within this tile for a given X range.
     * @param worldX World X position in tile units
     * @param entityWidth Entity width in tile units
     * @param tileWorldX This tile's X position in tile units
     * @param tileWorldY This tile's Y position in tile units
     * @return Ground height in world tile units, or -1 if no ground found
     */
    public float findGroundHeight(float worldX, float entityWidth, int tileWorldX, int tileWorldY) {
        if (tileSet.usesFallbackCollision()) {
            // Fallback: top of tile is ground
            return tileWorldY + 1.0f;
        }
        
        CollisionMask mask = getCollisionMask();
        if (mask.isEmpty()) {
            return -1;
        }
        
        // Calculate which pixels of this tile the entity overlaps horizontally
        float overlapLeft = Math.max(worldX, tileWorldX);
        float overlapRight = Math.min(worldX + entityWidth, tileWorldX + 1);
        
        if (overlapLeft >= overlapRight) {
            return -1;  // No horizontal overlap
        }
        
        int pixelLeft = (int) ((overlapLeft - tileWorldX) * TILE_SIZE);
        int pixelRight = (int) Math.ceil((overlapRight - tileWorldX) * TILE_SIZE);
        pixelLeft = Math.max(0, Math.min(TILE_SIZE - 1, pixelLeft));
        pixelRight = Math.max(0, Math.min(TILE_SIZE - 1, pixelRight));
        
        // Find highest solid Y across the entity's width
        int highestPixelY = mask.findHighestSolidYInRange(pixelLeft, pixelRight, 0, TILE_SIZE - 1);
        
        if (highestPixelY < 0) {
            return -1;
        }
        
        // Convert pixel Y back to world coordinates
        // highestPixelY is 0-63, where 0 is bottom of tile
        // Ground height is just above the highest solid pixel
        return tileWorldY + (highestPixelY + 1) / (float) TILE_SIZE;
    }

    protected void render(Batch batch, Level level, WorldChunk chunk) {
        double viewportX = level.getViewportX();
        double viewportY = level.getViewportY();

        double tileScreenX = chunk.getWorldX() - viewportX;
        double tileScreenY = chunk.getWorldY() - viewportY;

        batch.draw(this.tileSet.getTexture(), (float) tileScreenX, (float) tileScreenY, (int) (Tile.TILE_SIZE * this.getX()), (int) (Tile.TILE_SIZE * this.getY()), Tile.TILE_SIZE, Tile.TILE_SIZE);
    }

    public String serialize() {
        StringBuilder sb = new StringBuilder();
        for (Vector2 frame : frames) {
            sb.append((int)frame.x);
            sb.append(",");
            sb.append((int)frame.y);
        }
        return sb.toString();
    }

    public static Tile deserialize(String serialized) {
        String[] split = serialized.split(",");

        return new Tile(Integer.parseInt(split[0]), Integer.parseInt(split[1]), TileSet.getTileSet("level1.set1.png"));
    }
}
