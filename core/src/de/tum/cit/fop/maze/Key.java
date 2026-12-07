package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;


/**
 * Represents a Key collectible item in the maze game.
 * <p>
 * The {@code Key} class manages the key's position, floating animation,
 * collection state, and rendering. Keys can be collected by the player to unlock doors
 * or gain other benefits within the game.
 * </p>
 *
 * <p>
 * Once collected, a Key will no longer be rendered on the screen. The class handles
 * the floating animation to make the key more visible and appealing to the player.
 * </p>
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class Key {
    // The current position of the Key in the game world.
    private Vector2 position;
    //The texture used to render the Key.
    private Texture texture;
    //The original Y-coordinate of the Key before any floating animation.
    private float originalY;
    // The amplitude of the floating animation (how high and low the key floats).
    private float floatAmplitude = 1f;
    // The speed at which the Key floats up and down.
    private float floatSpeed = 2f;
    // Timer to track the elapsed time for the floating animation.
    private float time = 0f;
    // Flag indicating whether the Key has been collected by the player.
    private boolean collected = false;
    // The width of the Key's texture.
    private float width;
    // The height of the Key's texture.
    private float height;

    /**
     * Constructs a new {@code Key} instance at the specified position with the given texture and dimensions.
     *
     * @param position    The position of the Key in the game world.
     * @param texturePath The file path to the Key's texture.
     * @param width       The width of the Key's texture.
     * @param height      The height of the Key's texture.
     */
    public Key(Vector2 position, String texturePath, float width, float height) {
        this.position = position;
        this.texture = new Texture(texturePath);
        this.originalY = position.y;
        this.width = width;
        this.height = height;
        this.collected = false;
    }

    /**
     * Retrieves the current position of the Key.
     *
     * @return A {@link Vector2} representing the Key's position.
     */
    public Vector2 getPosition() {
        return position;
    }

    /**
     * Checks whether the Key has been collected by the player.
     *
     * @return {@code true} if the Key has been collected; {@code false} otherwise.
     */
    public boolean isCollected() {
        return collected;
    }

    /**
     * Marks the Key as collected.
     * <p>
     * Once collected, the Key will no longer be rendered on the screen.
     * </p>
     */
    public void collect() {
        collected = true;
    }

    /**
     * Updates the Key's state each frame.
     * <p>
     * This method manages the floating animation by oscillating the Key's Y-coordinate
     * based on a sine wave function. The animation only occurs if the Key has not been collected.
     * </p>
     *
     * @param delta The time in seconds since the last update.
     */
    public void update(float delta) {
        if (!collected) {
            time += delta;
            position.y = originalY + (float) Math.sin(time * floatSpeed) * floatAmplitude;
        }
    }

    /**
     * Renders the Key on the screen using the specified {@code SpriteBatch}.
     * <p>
     * The Key is only rendered if it has not been collected by the player.
     * </p>
     *
     * @param batch The {@code SpriteBatch} used for rendering.
     */
    public void render(SpriteBatch batch) {
        if (!collected) {
            batch.draw(texture, position.x, position.y, width, height);
        }
    }

    /**
     * Disposes of the Key's resources.
     * <p>
     * This method should be called when the Key is no longer needed to free up resources.
     * </p>
     */
    public void dispose() {
        texture.dispose();
    }
}
