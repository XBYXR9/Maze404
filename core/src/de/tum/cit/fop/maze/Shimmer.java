package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

/**
 * Represents a Shimmer collectible in the maze game.
 * <p>
 * The {@code Shimmer} class manages the shimmering item's position, animation,
 * and collection state. When collected, it temporarily increases the player's movement speed.
 * </p>
 *
 * <p>
 * The shimmer floats vertically to attract the player's attention. It oscillates up and down
 * based on a sine wave to create a natural floating effect.
 * </p>
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class Shimmer {
    // The current position of the shimmer in the game world.
    private Vector2 position;
    // The animation representing the shimmer's shimmering effect.
    private Animation<TextureRegion> shimmerAnimation;
    // Tracks the state time for the shimmer's animation.
    private float stateTime;
    // Flag indicating whether the shimmer has been collected by the player.
    private boolean collected;
    // The texture used to render the shimmer.
    private Texture texture;
    // The original Y-coordinate of the shimmer before any floating animation.
    private float originalY;
    // The amplitude of the floating animation (how high and low the shimmer floats)
    private float floatAmplitude = 1f;
    // The speed at which the shimmer floats up and down.
    private float floatSpeed = 2f;
    // Timer to track the elapsed time for the floating animation.
    private float time = 0f;

    /**
     * Constructs a new {@code Shimmer} instance at the specified position with the given texture and frame dimensions.
     *
     * @param position     The position of the shimmer in the game world.
     * @param texturePath  The file path to the shimmer's texture sprite sheet.
     * @param frameWidth   The width of each frame in the sprite sheet.
     * @param frameHeight  The height of each frame in the sprite sheet.
     */
    public Shimmer(Vector2 position, String texturePath, int frameWidth, int frameHeight) {
        this.position = position;
        this.stateTime = 0;
        this.collected = false;
        this.texture = new Texture(texturePath);
        this.originalY = position.y;

        // Load the texture and split it into frames for animation
        TextureRegion[][] tmpFrames = TextureRegion.split(texture, frameWidth, frameHeight);
        TextureRegion[] shimmerFrames = new TextureRegion[tmpFrames[0].length];
        System.arraycopy(tmpFrames[0], 0, shimmerFrames, 0, tmpFrames[0].length);

        // Create the animation with a frame duration of 0.15 seconds
        shimmerAnimation = new Animation<>(0.15f, shimmerFrames);
    }

    /**
     * Updates the shimmer's animation state and applies floating motion.
     * <p>
     * This method increments the animation state time and adjusts the shimmer's Y-coordinate
     * based on a sine wave to create a floating effect. The shimmer only moves if it has not been collected.
     * </p>
     *
     * @param delta The time in seconds since the last update.
     */
    public void update(float delta) {
        stateTime += delta;
        time += delta;
        position.y = originalY + (float) Math.sin(time * floatSpeed) * floatAmplitude;
    }

    /**
     * Renders the shimmer on the screen using the specified {@code SpriteBatch}.
     * <p>
     * The shimmer is only rendered if it has not been collected by the player.
     * </p>
     *
     * @param batch The {@code SpriteBatch} used for rendering.
     */
    public void render(SpriteBatch batch) {
        if (!collected) {
            TextureRegion currentFrame = shimmerAnimation.getKeyFrame(stateTime, true);
            batch.draw(currentFrame, position.x, position.y, 4, 4);
        }
    }

    /**
     * Determines whether the shimmer has been collected by the player.
     *
     * @return {@code true} if the shimmer has been collected; {@code false} otherwise.
     */
    public boolean isCollected() {
        return collected;
    }

    /**
     * Marks the shimmer as collected.
     * <p>
     * Once collected, the shimmer will no longer be rendered on the screen.
     * </p>
     */
    public void collect() {
        this.collected = true;
    }

    /**
     * Retrieves the current position of the shimmer.
     *
     * @return The {@link Vector2} representing the shimmer's position.
     */
    public Vector2 getPosition() {
        return position;
    }
}