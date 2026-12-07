package de.tum.cit.fop.maze;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;


/**
 * Represents a Ghost enemy in the maze game.
 * <p>
 * The {@code Ghost} class manages the ghost's position, movement, animations,
 * state (whether it's following the player), damage dealing, and rendering.
 * Ghosts follow the player when within a certain radius and stop following
 * after being out of range for a specified duration.
 * </p>
 *
 * <p>
 * Ghosts can inflict damage on the player if they come into close proximity,
 * respecting a cooldown period between consecutive damage instances.
 * </p>
 *
 * @author Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class Ghost {
    // The current position of the ghost in the game world.
    private Vector2 position;
    // The current velocity of the ghost.
    private Vector2 velocity;
    //The movement speed of the ghost in units per second.
    private final float SPEED = 25f;
    // Flag indicating whether the ghost is currently following the player.
    private boolean isFollowing;
    // Timer to track how long the ghost has been out of the player's radius.
    private float outOfRadiusTimer = 0f;
    // Maximum duration (in seconds) the ghost remains out of the player's radius before stopping follow.
    private final float maxOutOfRadiusTime = 3.5f;
    // Animation for the ghost moving upwards.
    private Animation<TextureRegion> animationUp;
    // Animation for the ghost moving downwards.
    private Animation<TextureRegion> animationDown;
    // Animation for the ghost moving to the left.
    private Animation<TextureRegion> animationLeft;
    // Animation for the ghost moving to the right.
    private Animation<TextureRegion> animationRight;
    // The current animation being played based on the ghost's movement direction.
    private Animation<TextureRegion> currentAnimation;
    // Tracks the state time for animations.
    private float stateTime;
    // Cooldown duration (in seconds) between consecutive damage instances.
    private float damageCooldown = 2.0f;
    // Timer to track time elapsed since the last damage was dealt.
    private float timeSinceLastDamage = 0f;


    /**
     * Constructs a new {@code Ghost} instance with the specified parameters.
     *
     * @param x           The initial X-coordinate of the ghost.
     * @param y           The initial Y-coordinate of the ghost.
     * @param texturePath The file path to the ghost's texture sprite sheet.
     * @param frameWidth  The width of each frame in the sprite sheet.
     * @param frameHeight The height of each frame in the sprite sheet.
     */
    public Ghost(float x, float y, String texturePath, int frameWidth, int frameHeight) {
        position = new Vector2(x, y);
        velocity = new Vector2(0, 0);
        isFollowing = false;
        this.stateTime = 0f;

        // Load the texture and split it into frames for animations
        Texture texture = new Texture(texturePath);
        TextureRegion[][] tmpFrames = TextureRegion.split(texture, frameWidth, frameHeight);

        // Initialize animations
        animationDown = createAnimation(tmpFrames, 0, 0, 3);
        animationLeft = createAnimation(tmpFrames, 0, 3, 3);
        animationRight = createAnimation(tmpFrames, 0, 6, 3);
        animationUp = createAnimation(tmpFrames, 0, 9, 3);
        // Set the default animation
        currentAnimation = animationDown;
    }

    /**
     * Creates an animation from a subset of frames in the sprite sheet.
     *
     * @param frames      A 2D array of {@code TextureRegion} representing split frames.
     * @param row         The row in the sprite sheet from which to start the animation.
     * @param startColumn The starting column in the specified row for the animation frames.
     * @param count       The number of frames to include in the animation.
     * @return A new {@code Animation<TextureRegion>} instance.
     */
    private Animation<TextureRegion> createAnimation(TextureRegion[][] frames, int row, int startColumn, int count) {
        TextureRegion[] animationFrames = new TextureRegion[count];
        for (int i = 0; i < count; i++) {
            animationFrames[i] = frames[row][startColumn + i];
        }
        return new Animation<TextureRegion>(0.4f, animationFrames);
    }

    /**
     * Updates the ghost's state each frame.
     *
     * @param playerPosition The current position of the player.
     * @param walls          An array of collision rectangles representing walls.
     * @param deltaTime      The time elapsed since the last frame (in seconds).
     */
    public void update(Vector2 playerPosition, Array<Rectangle> walls, float deltaTime) {
        stateTime += deltaTime;
        timeSinceLastDamage += deltaTime;
        float distance = position.dst(playerPosition);
        // Player is within a very close range; ghost stops following
        if (distance <= 10) {
            isFollowing = false;
            outOfRadiusTimer = 0f;
            return;
        } else if (distance < 40) {
            // Player is within follow range; ghost starts/stays following
            isFollowing = true;
            outOfRadiusTimer = 0f;
        } else {
            // Player is outside follow range; increment the out of radius timer
            outOfRadiusTimer += deltaTime;
        }

        if (outOfRadiusTimer >= maxOutOfRadiusTime) {
            // Ghost has been out of range for too long; stop following
            isFollowing = false;
            return;
        }

        if (isFollowing) {
            // Calculate velocity towards the player
            velocity.set(playerPosition).sub(position).nor().scl(SPEED * deltaTime);
            Vector2 nextPosition = new Vector2(position).add(velocity);

            // Create a rectangle for collision detection at the next position
            Rectangle ghostRect = new Rectangle(nextPosition.x, nextPosition.y, 10, 10);
            if (!isCollidingWithWalls(ghostRect, walls)) {
                // Move the ghost if there's no collision
                position.add(velocity);
            }

            // Update the current animation based on movement direction
            if (Math.abs(velocity.x) > Math.abs(velocity.y)) {
                currentAnimation = (velocity.x > 0) ? animationRight : animationLeft;
            } else {
                currentAnimation = (velocity.y > 0) ? animationUp : animationDown;
            }
        }
    }

    /**
     * Checks if the ghost's proposed position would collide with any walls.
     *
     * @param ghostRect The rectangle representing the ghost's next position.
     * @param walls     An array of {@code Rectangle} representing walls.
     * @return {@code true} if a collision with a wall is detected; {@code false} otherwise.
     */
    public boolean isCollidingWithWalls(Rectangle ghostRect, Array<Rectangle> walls) {
        for (Rectangle wall : walls) {
            if (ghostRect.overlaps(wall)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Determines whether the ghost deals damage to the player.
     *
     * @param playerPosition The current position of the player.
     * @return {@code true} if damage is dealt; {@code false} otherwise.
     */
    public boolean dealsDamage(Vector2 playerPosition) {
        if (timeSinceLastDamage >= damageCooldown && position.dst(playerPosition) <= 10) {
            timeSinceLastDamage = 0f;
            return true;
        }
        return false;
    }

    /**
     * Renders the ghost on the screen using the specified {@code SpriteBatch}.
     *
     * @param batch The {@code SpriteBatch} used for rendering.
     */
    public void render(SpriteBatch batch) {
        TextureRegion currentFrame = currentAnimation.getKeyFrame(stateTime, true);
        batch.draw(currentFrame, position.x, position.y, 10, 10);
    }

    /**
     * Retrieves the current position of the ghost.
     *
     * @return The {@link Vector2} representing the ghost's position.
     */
    public Vector2 getPosition() {
        return position;
    }

}

