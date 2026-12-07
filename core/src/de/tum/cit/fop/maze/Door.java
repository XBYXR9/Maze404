package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.audio.Sound;

/**
 * Represents a door within the maze game.
 * <p>
 * The {@code Door} class manages the door's position, animation,
 * state (open or closed), rotation, and associated sounds.
 * It handles updating the door's state based on collected keys
 * and renders the door with the appropriate animation frame.
 * </p>
 *
 * <p>
 * The door opens when the player has collected the required number of keys.
 * Upon opening, an unlock sound is played, and the door's animation progresses.
 * </p>
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class Door {
    //The position of the door in the game world.
    private Vector2 position;
    //The animation representing the door's opening sequence.
    private Animation<TextureRegion> animation;
    //Tracks the elapsed time for the door's animation state.
    private float animationStateTime;
    //Indicates whether the door is currently open.
    private boolean isOpen;
    //The X and Y-coordinate of the door (Unused and can be removed for consistency)
    private float DoorX, DoorY;
    //The rotation angle of the door in degrees.
    private float rotationAngle;
    //The sound played when the door is unlocked.
    private Sound unlockSound;
    //Flag to ensure the unlock sound is played only once when opening.
    private boolean soundPlayed = false;

    /**
     * Constructs a new {@code Door} with the specified position and animation.
     *
     * @param position   The position of the door in the game world.
     * @param animation  The animation representing the door's opening sequence.
     */
    public Door(Vector2 position, Animation<TextureRegion> animation) {
        this.position = position;
        this.animation = animation;
        this.animationStateTime = 0f;
        this.isOpen = false;
        this.rotationAngle = 0f;
        unlockSound = Gdx.audio.newSound(Gdx.files.internal("unlock.mp3"));

    }

    /**
     * Sets the door's open state.
     *
     * @param open {@code true} to open the door; {@code false} to close it.
     */
    public void setOpen(boolean open) {
        isOpen = open;
    }

    /**
     * Updates the door's state based on the number of collected keys.
     * <p>
     * If the number of collected keys meets or exceeds the required keys
     * and the door is not already open, this method progresses the door's
     * opening animation. It plays the unlock sound once and updates the
     * door's open state when the animation finishes.
     * </p>
     *
     * @param deltaTime     The time in seconds since the last update.
     * @param collectedKeys The number of keys the player has collected.
     * @param requiredKeys  The number of keys required to open the door.
     * @param sound   The sound played when the door is unlocked.
     */
    public void update(float deltaTime, int collectedKeys, int requiredKeys, float sound, boolean hextechCollected , int currentLevel) {
        if (collectedKeys >= requiredKeys && !isOpen) {
            if (currentLevel == 4 && !hextechCollected) {
                return; // Do not open if Hextech is not collected
            }
            animationStateTime += deltaTime;
            if (!soundPlayed) {
                unlockSound.play(sound);
                soundPlayed = true;
            }
            if (animation.isAnimationFinished(animationStateTime)) {
                isOpen = true;
            }
        }
    }

    /**
     * Sets whether the unlock sound has been played.
     *
     * @param soundPlayed {@code true} if the unlock sound has been played; {@code false} otherwise.
     */
    public void setSoundPlayed(boolean soundPlayed) {
        this.soundPlayed = soundPlayed;
    }

    /**
     * Checks if the door is currently open.
     *
     * @return {@code true} if the door is open; {@code false} otherwise.
     */
    public boolean isOpen() {
        return isOpen;
    }

    /**
     * Sets the rotation angle of the door.
     *
     * @param angle The rotation angle in degrees.
     */
    public void setRotation(float angle) {
        this.rotationAngle = angle;
    }

    /**
     * Renders the door using the provided {@code SpriteBatch}.
     * <p>
     * This method draws the current frame of the door's animation at the door's position,
     * applying any specified rotation.
     * </p>
     *
     * @param batch The {@code SpriteBatch} used for rendering.
     */
    public void render(SpriteBatch batch) {
        TextureRegion currentFrame = animation.getKeyFrame(animationStateTime, false);
        batch.draw(currentFrame, position.x + 8, position.y + 8, 0, 0, 16, 16, 1, 1, rotationAngle);
    }
}
