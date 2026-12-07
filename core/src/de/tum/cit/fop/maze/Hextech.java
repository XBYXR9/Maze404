package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;


/**
 * Represents a Hextech collectible item in the maze game.
 * <p>
 * The {@code Hextech} class manages the item's position, floating animation,
 * collection state, and rendering. Hextech items oscillate vertically to create
 * a floating effect and can be collected by the player upon collision.
 * </p>
 *
 * <p>
 * Once collected, a Hextech item will no longer be rendered on the screen.
 * Collecting a Hextech may trigger special effects or abilities within the game.
 * </p>
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class Hextech {
    // The current position of the Hextech item in the game world.
    private Vector2 position;
    // The texture used to render the Hextech item.
    private Texture texture;
    // The original Y-coordinate of the Hextech item before any floating animation.
    private float originalY;
    // The amplitude of the floating animation (how high and low the item floats).
    private float floatAmplitude = 0.5f;
    // The speed at which the Hextech item floats up and down.
    private float floatSpeed = 2f;
    // Timer to track the elapsed time for the floating animation.
    private float time = 0f;
    // Flag indicating whether the Hextech item has been collected by the player.
    private boolean collected = false;


    /**
     * Constructs a new {@code Hextech} instance at the specified position with the given texture.
     *
     * @param position    The position of the Hextech item in the game world.
     * @param texturePath The file path to the Hextech item's texture.
     */
    public Hextech(Vector2 position, String texturePath) {
        this.position = position;
        texture = new Texture(texturePath);
        this.originalY = position.y;
    }

    /**
     * Updates the Hextech item's state.
     * <p>
     * This method manages the floating animation by oscillating the item's Y-coordinate
     * based on a sine wave function. The animation only occurs if the Hextech has not been collected.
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
     * Renders the Hextech item on the screen using the specified {@code SpriteBatch}.
     * <p>
     * The Hextech item is only rendered if it has not been collected by the player.
     * </p>
     *
     * @param batch The {@code SpriteBatch} used for rendering.
     */
    public void render(SpriteBatch batch) {
        if (!collected) {
            batch.draw(texture, position.x, position.y, 2, 2);
        }
    }

    /**
     * Retrieves the current position of the Hextech item.
     *
     * @return A {@link Vector2} representing the Hextech item's position.
     */
    public Vector2 getPosition() {
        return position;
    }

    /**
     * Checks if the Hextech item has been collected by the player based on collision detection.
     * <p>
     * This method determines if the player's bounding box intersects with the Hextech item's bounding box.
     * If a collision is detected, the Hextech is marked as collected.
     * </p>
     *
     * @param playerPosition The current position of the player.
     * @param playerWidth    The width of the player's bounding box.
     * @param playerHeight   The height of the player's bounding box.
     * @return {@code true} if the Hextech is collected; {@code false} otherwise.
     */
    public boolean isCollected(Vector2 playerPosition, float playerWidth, float playerHeight) {
        boolean collides = playerPosition.x < position.x + 2 &&
                playerPosition.x + playerWidth > position.x &&
                playerPosition.y < position.y + 2 &&
                playerPosition.y + playerHeight > position.y;
        if (collides) {
            collected = true;
        }
        return collides;
    }

    /**
     * Disposes of the Hextech item's resources.
     * <p>
     * This method should be called when the Hextech item is no longer needed to free up resources.
     * </p>
     */
    public void dispose() {
        texture.dispose();
    }
}
