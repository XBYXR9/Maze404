package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;


/**
 * Represents a Heart collectible in the maze game.
 * <p>
 * The {@code Heart} class manages the heart's position, animation, and collection state.
 * Hearts can be collected by the player to restore health or gain other benefits.
 * </p>
 *
 * <p>
 * Once collected, a heart will no longer be rendered on the screen.
 * </p>
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class Heart {
    // The current position of the heart in the game world.
    private Vector2 position;
    //The animation representing the heart's floating effect.
    private Animation<TextureRegion> heartAnimation;
    //Tracks the state time for the heart's animation.
    private float stateTime;
    //Flag indicating whether the heart has been collected by the player.
    private boolean collected;
    //The texture used for the heart's animation frames.
    private Texture texture;


    /**
     * Constructs a new {@code Heart} instance at the specified position with the given texture and frame dimensions.
     *
     * @param position    The position of the heart in the game world.
     * @param texture1 The file path to the heart's texture sprite sheet.
     * @param frameWidth  The width of each frame in the sprite sheet.
     * @param frameHeight The height of each frame in the sprite sheet.
     */
    public Heart(Vector2 position, String texture1, int frameWidth, int frameHeight) {
        this.position = position;
        this.stateTime = 0;
        this.collected = false;
        // Load the texture and split it into frames for the animation
        texture = new Texture(texture1);
        TextureRegion[][] tmpFrames = TextureRegion.split(texture, frameWidth, frameHeight);
        // Extract frames for the heart animation
        TextureRegion[] heartFrames = new TextureRegion[tmpFrames[0].length];
        System.arraycopy(tmpFrames[0], 0, heartFrames, 0, tmpFrames[0].length);
        // Create the animation with a frame duration of 0.15 seconds
        heartAnimation = new Animation<>(0.15f, heartFrames);
    }

    /**
     * Renders the heart on the screen using the specified {@code SpriteBatch}.
     * <p>
     * The heart is only rendered if it has not been collected by the player.
     * </p>
     *
     * @param batch The {@code SpriteBatch} used for rendering.
     */
    public void render(SpriteBatch batch) {
        if (!collected) {
            TextureRegion currentFrame = heartAnimation.getKeyFrame(stateTime, true);
            batch.draw(currentFrame, position.x, position.y, 8, 8);
        }
    }


    /**
     * Updates the heart's animation state.
     *
     * @param delta The time in seconds since the last update.
     */
    public void update(float delta) {
        stateTime += delta;
    }

    /**
     * Checks whether the heart has been collected by the player.
     *
     * @return {@code true} if the heart has been collected; {@code false} otherwise.
     */
    public boolean isCollected() {
        return collected;
    }

    /**
     * Marks the heart as collected.
     * <p>
     * Once collected, the heart will no longer be rendered on the screen.
     * </p>
     */
    public void collect() {
        this.collected = true;
    }


    /**
     * Retrieves the current position of the heart.
     *
     * @return The {@link Vector2} representing the heart's position.
     */
    public Vector2 getPosition() {
        return position;
    }
}

