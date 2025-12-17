package me.falat.starklaunonline;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.TextureData;

import java.util.HashMap;

public class TileSet {
    private Texture texture;
    private String assetPath;
    
    // Collision masks indexed by tile position in tileset: masks[tileX][tileY]
    private HashMap<Long, CollisionMask> collisionMasks = new HashMap<>();
    
    // Alpha threshold for considering a pixel solid (0-255)
    private static final int ALPHA_THRESHOLD = 10;
    
    // Set to true to use simple solid collision instead of pixel-perfect
    private boolean useFallbackCollision = false;

    private static HashMap<String, TileSet> tileSets = new HashMap<>();

    public static TileSet getTileSet(String assetsPath) {
        if (tileSets.containsKey(assetsPath)) {
            return tileSets.get(assetsPath);
        }
        else {
            TileSet set = new TileSet(assetsPath);
            tileSets.put(assetsPath, set);
            return set;
        }
    }

    private TileSet(String assetPath) {
        this.assetPath = assetPath;
        texture = new Texture(assetPath);
        generateCollisionMasks();
    }

    /**
     * Generate collision masks for all tiles in this tileset.
     */
    private void generateCollisionMasks() {
        try {
            // Get pixel data from texture
            TextureData textureData = texture.getTextureData();
            if (!textureData.isPrepared()) {
                textureData.prepare();
            }
            Pixmap pixmap = textureData.consumePixmap();
            
            int textureWidth = pixmap.getWidth();
            int textureHeight = pixmap.getHeight();
            int tilesX = textureWidth / Tile.TILE_SIZE;
            int tilesY = textureHeight / Tile.TILE_SIZE;
            
            Pixmap.Format format = pixmap.getFormat();
            
            // Generate mask for each tile
            for (int tileX = 0; tileX < tilesX; tileX++) {
                for (int tileY = 0; tileY < tilesY; tileY++) {
                    CollisionMask mask = createMaskForTile(pixmap, tileX, tileY, format);
                    long key = packCoords(tileX, tileY);
                    collisionMasks.put(key, mask);
                }
            }
            
            // Dispose pixmap if we own it
            if (textureData.disposePixmap()) {
                pixmap.dispose();
            }
        } catch (Exception e) {
            System.err.println("Failed to generate collision masks, using fallback: " + e.getMessage());
            useFallbackCollision = true;
        }
    }
    
    /**
     * Create a collision mask for a specific tile in the tileset.
     */
    private CollisionMask createMaskForTile(Pixmap pixmap, int tileX, int tileY, Pixmap.Format format) {
        boolean[][] solid = new boolean[Tile.TILE_SIZE][Tile.TILE_SIZE];
        
        int basePixelX = tileX * Tile.TILE_SIZE;
        // tileY in tileset matches srcY in rendering: tileY=0 is top row of texture
        int basePixelY = tileY * Tile.TILE_SIZE;
        
        // For formats without alpha, treat all pixels as solid
        boolean hasAlpha = (format == Pixmap.Format.RGBA8888 || 
                           format == Pixmap.Format.RGBA4444 ||
                           format == Pixmap.Format.Alpha ||
                           format == Pixmap.Format.LuminanceAlpha);
        
        for (int x = 0; x < Tile.TILE_SIZE; x++) {
            for (int y = 0; y < Tile.TILE_SIZE; y++) {
                int pixmapX = basePixelX + x;
                // Game Y=0 is bottom of tile, but pixmap Y=0 is top
                // So flip Y within the tile: game y=0 -> pixmap y=63, game y=63 -> pixmap y=0
                int pixmapY = basePixelY + (Tile.TILE_SIZE - 1 - y);
                
                if (pixmapX >= 0 && pixmapX < pixmap.getWidth() && 
                    pixmapY >= 0 && pixmapY < pixmap.getHeight()) {
                    if (hasAlpha) {
                        int pixel = pixmap.getPixel(pixmapX, pixmapY);
                        int alpha = extractAlpha(pixel, format);
                        solid[x][y] = (alpha >= ALPHA_THRESHOLD);
                    } else {
                        // No alpha channel - all pixels are solid
                        solid[x][y] = true;
                    }
                }
            }
        }
        
        return new CollisionMask(solid);
    }
    
    /**
     * Extract alpha value from pixel based on format.
     */
    private int extractAlpha(int pixel, Pixmap.Format format) {
        switch (format) {
            case RGBA8888:
                return pixel & 0xFF;  // Alpha in lowest 8 bits
            case RGBA4444:
                return (pixel & 0xF) * 17;  // Scale 0-15 to 0-255
            case Alpha:
                return pixel & 0xFF;
            case LuminanceAlpha:
                return pixel & 0xFF;
            case RGB888:
            case RGB565:
                return 255;  // No alpha channel, assume fully opaque
            default:
                return pixel & 0xFF;
        }
    }
    
    /**
     * Check if we should use fallback (solid box) collision.
     */
    public boolean usesFallbackCollision() {
        return useFallbackCollision;
    }
    
    /**
     * Get the collision mask for a tile at the given position in the tileset.
     * @param tileX X position in tileset (which tile column)
     * @param tileY Y position in tileset (which tile row)
     */
    public CollisionMask getCollisionMask(int tileX, int tileY) {
        long key = packCoords(tileX, tileY);
        CollisionMask mask = collisionMasks.get(key);
        if (mask == null) {
            // Return empty mask if tile doesn't exist
            return CollisionMask.createEmpty(Tile.TILE_SIZE, Tile.TILE_SIZE);
        }
        return mask;
    }
    
    private static long packCoords(int x, int y) {
        return ((long) x << 32) | (y & 0xFFFFFFFFL);
    }

    public Texture getTexture() {
        return texture;
    }
}
