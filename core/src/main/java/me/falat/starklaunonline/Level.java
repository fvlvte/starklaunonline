package me.falat.starklaunonline;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Batch;
import me.falat.starklaunonline.ui.LevelEditor;

import java.util.HashMap;
import java.util.LinkedList;

public class Level {
    protected final double VIEWPORT_SIZE = 16;

    protected double xViewport;
    protected double yViewport;

    protected boolean isInEditMode = true;

    protected Entity player = new Entity(this);

    protected boolean viewportChanged = true;

    protected static final double SCREEN_WIDTH = 1024;
    protected static final double SCREEN_HEIGHT = 1024;

    protected LevelEditor levelEditor = new LevelEditor("level1", this);

    protected HashMap<Integer, HashMap<Integer, WorldChunk>> worldChunks;

    public Level() {
        this.worldChunks = new HashMap<>();
    }

    public void setInEditMode() {
        this.isInEditMode = false;
    }

    public boolean getIsInEditMode() {
        return this.isInEditMode;
    }

    private boolean isInXLeftMovement = false;
    private boolean isInXRightMovement = false;

    public boolean keyDown(int keycode) {
        if (keycode == Input.Keys.RIGHT) {
            this.player.setHoldBaseMomentum(true);
            this.player.setXMomentumDirection(1.0f);
            this.isInXRightMovement = true;
        }
        else if (keycode == Input.Keys.LEFT) {
            this.player.setHoldBaseMomentum(true);
            this.player.setXMomentumDirection(-1.0f);
            this.isInXLeftMovement = true;
        }
        else if(keycode == Input.Keys.SHIFT_LEFT) {
            this.player.setMomentumCap(4.0f);
        }
        return false;
    }

    public boolean keyUp(int keycode) {
        if (keycode == Input.Keys.RIGHT) {
            this.isInXRightMovement = false;
            this.player.setHoldBaseMomentum(isInXLeftMovement);
            if (isInXLeftMovement) {
                this.player.setXMomentumDirection(-1.0f);
            }
        }
        else if (keycode == Input.Keys.LEFT) {
            this.isInXLeftMovement = false;
            this.player.setHoldBaseMomentum(isInXRightMovement);
            if (isInXRightMovement) {
                this.player.setXMomentumDirection(1.0f);
            }
        }
        else if(keycode == Input.Keys.SPACE) {
            this.player.jump();
        }
        else if(keycode == Input.Keys.SHIFT_LEFT) {
            this.player.setMomentumCap(2.0f);
        }
        return false;
    }

    public double getViewportX() {
        return this.xViewport;
    }

    public double getViewportY() {
        return this.yViewport;
    }

    public void setViewportX(double xViewport) {
        this.xViewport = xViewport;
    }

    public void setViewportY(double yViewport) {
        this.yViewport = yViewport;
    }

    public WorldChunk getWorldChunk(int worldX, int worldY) {
        if (!this.worldChunks.containsKey(worldX)) {
            return null;
        }
        return this.worldChunks.get(worldX).get(worldY);
    }

    public void setWorldChunk(WorldChunk w, int tileX, int tileY) {
        if(!this.worldChunks.containsKey(tileX)) {
            this.worldChunks.put(tileX, new HashMap<>());
        }

        this.worldChunks.get(tileX).put(tileY, w);
    }

    public void setWorldChunk(WorldChunk w) {
        int tileX = w.getWorldX() / Tile.TILE_SIZE;
        int tileY = w.getWorldY() / Tile.TILE_SIZE;

        if(!this.worldChunks.containsKey(tileX)) {
            this.worldChunks.put(tileX, new HashMap<>());
        }

        this.worldChunks.get(tileX).put(tileY, w);
    }

    public LinkedList<WorldChunk> getChunksToRender() {
        LinkedList<WorldChunk> chunks = new LinkedList<>();

        for(int x = 0; x < SCREEN_WIDTH / Tile.TILE_SIZE; x++) {
            for(int y = 0; y < SCREEN_HEIGHT / Tile.TILE_SIZE; y++) {
                int xIndexToRender = (int)Math.floor(xViewport / Tile.TILE_SIZE) + x;
                int yIndexToRender = (int)Math.floor(yViewport / Tile.TILE_SIZE) + y;

                if(worldChunks.get(xIndexToRender) == null) {
                    continue;
                }

                WorldChunk chunk = worldChunks.get(xIndexToRender).get(yIndexToRender);

                if(chunk != null) {
                    chunks.add(chunk);
                }
            }
        }

        return chunks;
    }

    public String serialize() {
        StringBuilder sb = new StringBuilder();

        worldChunks.forEach((x, xAxis) -> {
            worldChunks.get(x).forEach((y, chunk) -> {
                sb.append(chunk.serialize() + "#");
            });
        });

        sb.delete(sb.length() - 1, sb.length());

        return sb.toString();
    }

    public static Level deserialize(String serialized) {
        Level level = new Level();
        String[] split = serialized.split("#");

        for(int i = 0; i < split.length; i++) {
            level.setWorldChunk(WorldChunk.deserialize(split[i]));
        }

        return level;
    }

    public void renderWorldChunk(WorldChunk chunk, Batch batch) {
        chunk.getLayers().forEach(layer -> {
            layer.render(batch, this, chunk);
        });
    }

    public void renderWorld(Batch batch) {
        this.player.simulatePhysics(Gdx.graphics.getDeltaTime());
        LinkedList<WorldChunk> chunksToRender = getChunksToRender();

        batch.setColor(1.0f, 1.0f, 1.0f, 1.0f);

        chunksToRender.forEach(tile -> {
            this.renderWorldChunk(tile, batch);
        });

        this.player.render(batch, this);

        if(isInEditMode) {
            levelEditor.render(batch);
        }
    }

    /**
     * Check if a tile chunk exists at the given tile coordinates.
     */
    public boolean hasTileAt(int tileX, int tileY) {
        WorldChunk chunk = this.getWorldChunk(tileX, tileY);
        return chunk != null && !chunk.getLayers().isEmpty();
    }

    /**
     * AABB collision check - all values in tile units.
     */
    public boolean checkBoundingBox(float x1, float y1, float w1, float h1, float x2, float y2, float w2, float h2) {
        return (x1 < x2 + w2) && (x1 + w1 > x2) && (y1 < y2 + h2) && (y1 + h1 > y2);
    }
    
    /**
     * Check fine (pixel-level) collision between entity and a specific tile.
     * Uses the tile's texture alpha to determine solid pixels.
     * 
     * @param entityX Entity X position in tile units
     * @param entityY Entity Y position in tile units
     * @param entityW Entity width in tile units
     * @param entityH Entity height in tile units
     * @param tileX Tile X coordinate
     * @param tileY Tile Y coordinate
     * @return true if collision detected at pixel level
     */
    public boolean checkFineCollision(float entityX, float entityY, float entityW, float entityH,
                                       int tileX, int tileY) {
        WorldChunk chunk = this.getWorldChunk(tileX, tileY);
        if (chunk == null || chunk.getLayers().isEmpty()) {
            return false;
        }
        
        // Quick AABB rejection first
        if (!checkBoundingBox(entityX, entityY, entityW, entityH, tileX, tileY, 1.0f, 1.0f)) {
            return false;
        }
        
        // Check each tile layer for pixel collision
        for (Tile tile : chunk.getLayers()) {
            if (tile.collidesWithEntity(entityX, entityY, entityW, entityH, tileX, tileY)) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * Check if entity can move horizontally to targetX.
     * Uses fine (pixel-level) collision based on tile texture content.
     */
    public boolean canMoveToHorizontal(Entity entity, float targetX) {
        float entityY = entity.getCoordinates().getY();
        float entityW = entity.getHitboxWidth();
        float entityH = entity.getHitboxHeight();

        // Calculate the range of tiles the entity would overlap at the new position
        // Add 1 to range to catch edge cases
        int minTileX = (int) Math.floor(targetX) - 1;
        int maxTileX = (int) Math.floor(targetX + entityW) + 1;
        int minTileY = (int) Math.floor(entityY) - 1;
        int maxTileY = (int) Math.floor(entityY + entityH) + 1;

        // Check all potentially overlapping tiles
        for (int tileX = minTileX; tileX <= maxTileX; tileX++) {
            for (int tileY = minTileY; tileY <= maxTileY; tileY++) {
                if (hasTileAt(tileX, tileY)) {
                    // Use fine collision checking
                    if (checkFineCollision(targetX, entityY, entityW, entityH, tileX, tileY)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * Check if entity can move vertically to targetY.
     * Uses fine (pixel-level) collision based on tile texture content.
     */
    public boolean canMoveToVertical(Entity entity, float targetY) {
        float entityX = entity.getCoordinates().getX();
        float entityW = entity.getHitboxWidth();
        float entityH = entity.getHitboxHeight();

        // Calculate the range of tiles the entity would overlap at the new position
        int minTileX = (int) Math.floor(entityX) - 1;
        int maxTileX = (int) Math.floor(entityX + entityW) + 1;
        int minTileY = (int) Math.floor(targetY) - 1;
        int maxTileY = (int) Math.floor(targetY + entityH) + 1;

        // Check all potentially overlapping tiles
        for (int tileX = minTileX; tileX <= maxTileX; tileX++) {
            for (int tileY = minTileY; tileY <= maxTileY; tileY++) {
                if (hasTileAt(tileX, tileY)) {
                    // Use fine collision checking
                    if (checkFineCollision(entityX, targetY, entityW, entityH, tileX, tileY)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    
    /**
     * Find the ground height at a given world X position for an entity.
     * Scans tiles below the entity to find the highest solid surface.
     * 
     * @param entityX Entity X position in tile units
     * @param entityY Current entity Y position (search starts here)
     * @param entityW Entity width in tile units
     * @param maxSearchDepth How many tiles below to search
     * @return Ground Y position (top of ground surface), or -1 if no ground found
     */
    public float findGroundHeight(float entityX, float entityY, float entityW, float maxSearchDepth) {
        float highestGround = -1;
        
        // Search tiles from entity position downward
        int minTileX = (int) Math.floor(entityX);
        int maxTileX = (int) Math.floor(entityX + entityW);
        int startTileY = (int) Math.floor(entityY);
        int endTileY = (int) Math.floor(entityY - maxSearchDepth);
        
        for (int tileX = minTileX; tileX <= maxTileX; tileX++) {
            for (int tileY = startTileY; tileY >= endTileY; tileY--) {
                WorldChunk chunk = getWorldChunk(tileX, tileY);
                if (chunk != null && !chunk.getLayers().isEmpty()) {
                    for (Tile tile : chunk.getLayers()) {
                        float groundHeight = tile.findGroundHeight(entityX, entityW, tileX, tileY);
                        if (groundHeight > highestGround && groundHeight <= entityY + 0.5f) {
                            // Found ground that's at or below entity (with small tolerance for step-up)
                            highestGround = groundHeight;
                        }
                    }
                }
            }
        }
        
        return highestGround;
    }
    
    /**
     * Try to move entity horizontally with slope/step-up support.
     * If direct movement is blocked, attempts to step up onto slopes.
     * 
     * @param entity The entity to move
     * @param targetX Target X position
     * @param maxStepHeight Maximum height the entity can step up (in tile units)
     * @return The result containing new X and Y positions, or null if movement is blocked
     */
    public MoveResult tryMoveHorizontalWithSlope(Entity entity, float targetX, float maxStepHeight) {
        float entityY = entity.getCoordinates().getY();
        float entityW = entity.getHitboxWidth();
        float entityH = entity.getHitboxHeight();
        
        // First, try direct horizontal movement
        if (canMoveToHorizontal(entity, targetX)) {
            // Movement is clear, but check if we need to snap down to ground
            float groundHeight = findGroundHeight(targetX, entityY, entityW, maxStepHeight + 0.5f);
            if (groundHeight > 0 && entityY - groundHeight < maxStepHeight && entityY - groundHeight > -0.1f) {
                // Snap to ground (for walking down slopes)
                return new MoveResult(targetX, groundHeight, true);
            }
            return new MoveResult(targetX, entityY, false);
        }
        
        // Direct movement blocked - try stepping up
        for (float stepY = 0.05f; stepY <= maxStepHeight; stepY += 0.05f) {
            float testY = entityY + stepY;
            
            // Check if we can move horizontally at this elevated position
            // Create a temporary check at the elevated position
            if (canMoveToPosition(targetX, testY, entityW, entityH)) {
                // Can move at this height - find the actual ground level there
                float groundHeight = findGroundHeight(targetX, testY + 0.1f, entityW, stepY + 0.5f);
                if (groundHeight > 0 && groundHeight <= testY + 0.1f) {
                    return new MoveResult(targetX, groundHeight, true);
                }
                return new MoveResult(targetX, testY, true);
            }
        }
        
        // Movement completely blocked
        return null;
    }
    
    /**
     * Check if an entity can exist at a given position (both X and Y).
     */
    public boolean canMoveToPosition(float x, float y, float width, float height) {
        int minTileX = (int) Math.floor(x) - 1;
        int maxTileX = (int) Math.floor(x + width) + 1;
        int minTileY = (int) Math.floor(y) - 1;
        int maxTileY = (int) Math.floor(y + height) + 1;

        for (int tileX = minTileX; tileX <= maxTileX; tileX++) {
            for (int tileY = minTileY; tileY <= maxTileY; tileY++) {
                if (hasTileAt(tileX, tileY)) {
                    if (checkFineCollision(x, y, width, height, tileX, tileY)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    
    /**
     * Result of a horizontal movement attempt with slope support.
     */
    public static class MoveResult {
        public final float x;
        public final float y;
        public final boolean adjustedY;  // True if Y was changed (stepped up/down)
        
        public MoveResult(float x, float y, boolean adjustedY) {
            this.x = x;
            this.y = y;
            this.adjustedY = adjustedY;
        }
    }
}
