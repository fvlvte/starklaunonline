package me.falat.starklaunonline;

/**
 * Stores a pixel-level collision mask for a single tile.
 * Each bit represents whether that pixel is solid (based on alpha threshold).
 */
public class CollisionMask {
    private final boolean[][] solid;
    private final int width;
    private final int height;
    
    // Cached bounding box for quick rejection
    private final int minX, minY, maxX, maxY;
    private final boolean isEmpty;
    
    public CollisionMask(boolean[][] solidPixels) {
        this.width = solidPixels.length;
        this.height = solidPixels.length > 0 ? solidPixels[0].length : 0;
        this.solid = solidPixels;
        
        // Calculate tight bounding box
        int tempMinX = width, tempMinY = height, tempMaxX = -1, tempMaxY = -1;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (solid[x][y]) {
                    if (x < tempMinX) tempMinX = x;
                    if (y < tempMinY) tempMinY = y;
                    if (x > tempMaxX) tempMaxX = x;
                    if (y > tempMaxY) tempMaxY = y;
                }
            }
        }
        
        this.minX = tempMinX;
        this.minY = tempMinY;
        this.maxX = tempMaxX;
        this.maxY = tempMaxY;
        this.isEmpty = (tempMaxX < 0);
    }
    
    /**
     * Check if a specific pixel is solid.
     * @param x Pixel X within the tile (0 to width-1)
     * @param y Pixel Y within the tile (0 to height-1)
     */
    public boolean isSolidAt(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return false;
        }
        return solid[x][y];
    }
    
    /**
     * Check if this mask collides with a rectangle (in pixel coordinates within tile).
     * @param rectX Rectangle left edge (pixels)
     * @param rectY Rectangle bottom edge (pixels)  
     * @param rectW Rectangle width (pixels)
     * @param rectH Rectangle height (pixels)
     */
    public boolean collidesWithRect(float rectX, float rectY, float rectW, float rectH) {
        if (isEmpty) return false;
        
        // Quick bounding box rejection
        if (rectX + rectW <= minX || rectX > maxX || 
            rectY + rectH <= minY || rectY > maxY) {
            return false;
        }
        
        // Check each pixel in the overlapping region
        int startX = Math.max(0, (int) rectX);
        int endX = Math.min(width - 1, (int) (rectX + rectW));
        int startY = Math.max(0, (int) rectY);
        int endY = Math.min(height - 1, (int) (rectY + rectH));
        
        for (int x = startX; x <= endX; x++) {
            for (int y = startY; y <= endY; y++) {
                if (solid[x][y]) {
                    return true;
                }
            }
        }
        
        return false;
    }
    
    /**
     * Find the highest solid Y coordinate within a vertical column range.
     * Returns -1 if no solid pixel found.
     */
    public int findHighestSolidY(int pixelX, int fromY, int toY) {
        if (isEmpty || pixelX < 0 || pixelX >= width) return -1;
        
        int startY = Math.max(0, Math.min(fromY, toY));
        int endY = Math.min(height - 1, Math.max(fromY, toY));
        
        for (int y = endY; y >= startY; y--) {
            if (solid[pixelX][y]) {
                return y;
            }
        }
        return -1;
    }
    
    /**
     * Find the highest solid Y coordinate across a range of X columns.
     * Useful for finding ground height under an entity's width.
     * @param fromX Start X pixel (inclusive)
     * @param toX End X pixel (inclusive)
     * @param searchFromY Start searching from this Y (typically entity bottom)
     * @param searchToY Search down to this Y
     * @return Highest solid Y found, or -1 if none
     */
    public int findHighestSolidYInRange(int fromX, int toX, int searchFromY, int searchToY) {
        if (isEmpty) return -1;
        
        int highestY = -1;
        int startX = Math.max(0, Math.min(fromX, toX));
        int endX = Math.min(width - 1, Math.max(fromX, toX));
        
        for (int x = startX; x <= endX; x++) {
            int y = findHighestSolidY(x, searchFromY, searchToY);
            if (y > highestY) {
                highestY = y;
            }
        }
        return highestY;
    }
    
    /**
     * Check if there's any solid pixel in a horizontal line at given Y.
     */
    public boolean hasSolidAtY(int y, int fromX, int toX) {
        if (isEmpty || y < 0 || y >= height) return false;
        
        int startX = Math.max(0, fromX);
        int endX = Math.min(width - 1, toX);
        
        for (int x = startX; x <= endX; x++) {
            if (solid[x][y]) return true;
        }
        return false;
    }
    
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean isEmpty() { return isEmpty; }
    
    /**
     * Create a fully solid mask (for tiles that should be completely solid).
     */
    public static CollisionMask createSolid(int width, int height) {
        boolean[][] solid = new boolean[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                solid[x][y] = true;
            }
        }
        return new CollisionMask(solid);
    }
    
    /**
     * Create an empty mask (for non-collidable tiles).
     */
    public static CollisionMask createEmpty(int width, int height) {
        return new CollisionMask(new boolean[width][height]);
    }
}

