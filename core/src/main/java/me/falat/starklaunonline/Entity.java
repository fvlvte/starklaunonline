package me.falat.starklaunonline;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Entity {
    protected WorldCoordinates coordinates;

    protected float velocityX;
    protected float velocityY;

    protected float maxSpeedX;

    protected float acceleration;
    protected float gravity;
    protected float jumpStrength;
    
    // Maximum height the entity can step up (for slopes/stairs)
    protected float maxStepHeight;

    protected boolean holdBaseMomentum = false;
    protected boolean isOnGround = false;

    protected float pixelWidth;
    protected float pixelHeight;

    // Entity hitbox in tile units
    protected float hitboxWidth;
    protected float hitboxHeight;

    protected float xDirection;

    Level level;

    protected TextureRegion textureRegion;

    public Entity(Level level) {
        this.coordinates = new WorldCoordinates(1.0f, 2.0f);
        this.velocityX = 0.0f;
        this.velocityY = 0.0f;
        this.gravity = 20.0f;        // Gravity acceleration (tiles/sec^2)
        this.jumpStrength = 10.0f;   // Initial upward velocity when jumping
        this.maxSpeedX = 6.0f;       // Max horizontal speed (tiles/sec)
        this.acceleration = 20.0f;   // Horizontal acceleration (tiles/sec^2)
        this.maxStepHeight = 0.5f;   // Can step up half a tile (32 pixels)

        this.pixelWidth = 64.0f;
        this.pixelHeight = 128.0f;

        // Hitbox is 1 tile wide, 2 tiles tall (matching the 64x128 sprite)
        this.hitboxWidth = 1.0f;
        this.hitboxHeight = 2.0f;

        this.xDirection = 0.0f;

        this.level = level;

        this.textureRegion = new TextureRegion(new Texture("entity.test.png"), 0, 0, 64, 128);
    }

    public WorldCoordinates getCoordinates() {
        return coordinates;
    }

    public float getHitboxWidth() {
        return hitboxWidth;
    }

    public float getHitboxHeight() {
        return hitboxHeight;
    }

    public void setHoldBaseMomentum(boolean holdBaseMomentum) {
        this.holdBaseMomentum = holdBaseMomentum;
    }

    public boolean isHoldBaseMomentum() {
        return holdBaseMomentum;
    }

    public void setMomentumCap(float cap) {
        this.maxSpeedX = cap * 3.0f;  // Scale for nicer feel
    }

    public float getMomentumCap() {
        return maxSpeedX;
    }

    public void setXMomentumDirection(float direction) {
        this.xDirection = direction;
    }

    public void jump() {
        if (isOnGround) {
            this.velocityY = jumpStrength;
            this.isOnGround = false;
        }
    }

    public void simulatePhysics(float delta) {
        // Clamp delta to avoid physics explosions on lag spikes
        delta = Math.min(delta, 1.0f / 30.0f);

        // --- Horizontal movement ---
        if (holdBaseMomentum && xDirection != 0.0f) {
            // Accelerate in the desired direction
            velocityX += xDirection * acceleration * delta;
            // Clamp to max speed
            if (velocityX > maxSpeedX) velocityX = maxSpeedX;
            if (velocityX < -maxSpeedX) velocityX = -maxSpeedX;
        } else {
            // Decelerate (friction)
            float friction = acceleration * delta;
            if (velocityX > 0) {
                velocityX -= friction;
                if (velocityX < 0) velocityX = 0;
            } else if (velocityX < 0) {
                velocityX += friction;
                if (velocityX > 0) velocityX = 0;
            }
        }

        // --- Check if we're still on ground ---
        if (isOnGround && velocityY <= 0) {
            // Probe slightly below to see if we're still supported
            float probeY = coordinates.getY() - 0.05f;
            if (level.canMoveToVertical(this, probeY)) {
                // No ground below us anymore, start falling
                isOnGround = false;
            }
        }

        // --- Apply gravity only when airborne ---
        if (!isOnGround) {
            velocityY -= gravity * delta;
            
            // Clamp falling speed to prevent tunneling
            if (velocityY < -30.0f) {
                velocityY = -30.0f;
            }
        } else if (velocityY <= 0) {
            // On ground and not jumping - no vertical velocity
            velocityY = 0;
        }

        // --- Apply horizontal movement with slope support ---
        if (velocityX != 0) {
            float newX = coordinates.getX() + velocityX * delta;
            
            // When on ground, use slope-aware movement
            if (isOnGround) {
                Level.MoveResult result = level.tryMoveHorizontalWithSlope(this, newX, maxStepHeight);
                if (result != null) {
                    coordinates.setX(result.x);
                    if (result.adjustedY) {
                        coordinates.setY(result.y);
                    }
                } else {
                    // Completely blocked
                    velocityX = 0;
                }
            } else {
                // In air - simple horizontal collision
                if (level.canMoveToHorizontal(this, newX)) {
                    coordinates.setX(newX);
                } else {
                    velocityX = 0;
                }
            }
        }

        // Clamp to world bounds
        if (coordinates.getX() < 0) {
            coordinates.setX(0);
            velocityX = 0;
        }

        // --- Apply vertical movement with collision ---
        if (velocityY != 0) {
            float newY = coordinates.getY() + velocityY * delta;
            
            if (velocityY < 0) {
                // Falling - check ground collision
                if (level.canMoveToVertical(this, newY)) {
                    coordinates.setY(newY);
                    isOnGround = false;
                } else {
                    // Hit ground - find the exact landing position using pixel-precise search
                    float landingY = findPreciseGroundLevel(coordinates.getY(), newY);
                    coordinates.setY(landingY);
                    velocityY = 0;
                    isOnGround = true;
                }
            } else {
                // Rising - check ceiling collision
                if (level.canMoveToVertical(this, newY)) {
                    coordinates.setY(newY);
                    isOnGround = false;
                } else {
                    // Hit ceiling - find exact position
                    float ceilingY = findCeilingLevel(coordinates.getY(), newY);
                    coordinates.setY(ceilingY);
                    velocityY = 0;
                }
            }
        }
        
        // --- Ground snapping when on ground (for slopes) ---
        if (isOnGround && velocityY == 0) {
            float groundHeight = level.findGroundHeight(coordinates.getX(), coordinates.getY() + 0.1f, 
                                                        hitboxWidth, maxStepHeight + 0.2f);
            if (groundHeight > 0) {
                float diff = coordinates.getY() - groundHeight;
                // Snap to ground if we're slightly above it (but not too far)
                if (diff > 0 && diff < maxStepHeight) {
                    coordinates.setY(groundHeight);
                }
            }
        }

        // Floor clamp (world boundary at Y=0)
        if (coordinates.getY() < 0) {
            coordinates.setY(0);
            velocityY = 0;
            isOnGround = true;
        }

        // --- Camera follow ---
        updateCameraFollow();
    }

    /**
     * Binary search to find the lowest valid Y when falling (highest ground level).
     * Uses pixel-precise collision for accurate slope landing.
     */
    private float findPreciseGroundLevel(float currentY, float targetY) {
        float high = currentY;
        float low = targetY;
        
        // Binary search for 12 iterations for pixel-level precision
        // At 64 pixels per tile, 12 iterations gives ~1/64 tile precision (1 pixel)
        for (int i = 0; i < 12; i++) {
            float mid = (high + low) / 2.0f;
            if (level.canMoveToVertical(this, mid)) {
                high = mid;  // Can go lower
            } else {
                low = mid;   // Can't go this low
            }
        }
        
        // Return the highest valid position (slightly above the collision)
        return high;
    }

    /**
     * Binary search to find the highest valid Y when rising (lowest ceiling level).
     */
    private float findCeilingLevel(float currentY, float targetY) {
        float low = currentY;
        float high = targetY;
        
        for (int i = 0; i < 8; i++) {
            float mid = (high + low) / 2.0f;
            if (level.canMoveToVertical(this, mid)) {
                low = mid;   // Can go higher
            } else {
                high = mid;  // Can't go this high
            }
        }
        
        return low;
    }

    private void updateCameraFollow() {
        float screenX = coordinates.getX() * Tile.TILE_SIZE - (float) level.getViewportX();
        float screenCenterX = Gdx.graphics.getWidth() / 2.0f;
        float deadZone = 100.0f;  // Pixels of dead zone before camera moves

        if (screenX > screenCenterX + deadZone) {
            level.setViewportX(level.getViewportX() + (screenX - screenCenterX - deadZone));
        } else if (screenX < screenCenterX - deadZone) {
            double newViewportX = level.getViewportX() + (screenX - screenCenterX + deadZone);
            level.setViewportX(Math.max(0, newViewportX));
        }
    }

    public void render(Batch batch, Level level) {
        batch.draw(textureRegion,
            coordinates.getX() * Tile.TILE_SIZE - (float) level.getViewportX(),
            coordinates.getY() * Tile.TILE_SIZE - (float) level.getViewportY(),
            pixelWidth, pixelHeight);
    }
}
