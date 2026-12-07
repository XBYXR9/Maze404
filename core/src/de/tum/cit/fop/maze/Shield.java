package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;


/**
 * Represents a Shield collectible item in the maze game.
 * <p>
 * The {@code Shield} class manages the shield's position, floating animation,
 * and rendering. Shields can be collected by the player to provide defensive
 * benefits, such as absorbing damage.
 * </p>
 *
 * <p>
 * The shield floats vertically to attract the player's attention. Once collected,
 * the shield will no longer be rendered on the screen.
 * </p>
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class Shield {
    // The current position of the shield in the game world.
    private Vector2 position;
    // The texture used to render the shield.
    private Texture texture;
    // The original Y-coordinate of the shield before any floating animation.
    private float originalY;
    // The amplitude of the floating animation (how high and low the shield floats).
    private float floatAmplitude = 1f;
    //  The speed at which the shield floats up and down.
    private float floatSpeed = 2f;
    // Timer to track the elapsed time for the floating animation.
    private float time = 0f;

    /**
     * Constructs a new {@code Shield} instance at the specified position with the given texture.
     *
     * @param position    The position of the shield in the game world.
     * @param texturePath The file path to the shield's texture.
     */
    public Shield(Vector2 position, String texturePath) {
        this.position = position;
        texture = new Texture(texturePath);
        this.originalY = position.y;
    }

    /**
     * Updates the shield's state each frame.
     * <p>
     * This method manages the floating animation by oscillating the shield's Y-coordinate
     * based on a sine wave function, creating a natural floating effect.
     * </p>
     *
     * @param delta The time in seconds since the last update.
     */
    public void update(float delta) {
        time += delta;
        position.y = originalY + (float) Math.sin(time * floatSpeed) * floatAmplitude;
    }

    /**
     * Renders the shield on the screen using the specified {@code SpriteBatch}.
     * <p>
     * The shield is drawn at its current position with the specified dimensions.
     * </p>
     *
     * @param batch The {@code SpriteBatch} used for rendering.
     */
    public void render(SpriteBatch batch) {
        batch.draw(texture, position.x, position.y, 4, 5);
    }

    /**
     * Retrieves the current position of the shield.
     *
     * @return A {@link Vector2} representing the shield's position.
     */
    public Vector2 getPosition() {
        return position;
    }

    /**
     * Determines whether the shield has been collected by the player based on collision detection.
     *
     * @param playerPosition The current position of the player.
     * @param playerWidth    The width of the player's bounding box.
     * @param playerHeight   The height of the player's bounding box.
     * @return {@code true} if the shield is collected; {@code false} otherwise.
     */
    public boolean isCollected(Vector2 playerPosition, float playerWidth, float playerHeight) {
        return playerPosition.x < position.x + 16 &&
                playerPosition.x + playerWidth > position.x &&
                playerPosition.y < position.y + 16 &&
                playerPosition.y + playerHeight > position.y;
    }
}

