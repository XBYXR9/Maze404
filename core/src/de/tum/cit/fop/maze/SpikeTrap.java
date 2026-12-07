package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;


/**
 * Represents a spike trap obstacle in the maze game.
 * The trap activates when a player comes within range, triggers an animation sequence,
 * and can deal damage to the player. The trap includes sound effects and
 * automatically resets after a specified time period.
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
class SpikeTrap {
    // Position of the trap in the game world
    private Vector2 position;
    // Indicates if the trap is in an active state
    private boolean isActive;
    // Indicates if the trap animation has been triggered
    private boolean isTriggered;
    // Tracks if damage has been dealt during the current activation
    private boolean hasDealtDamage;
    // Animation sequence for the spike trap
    private Animation<TextureRegion> spikeAnimation;
    // Current time in the animation sequence
    private float animationTime;
    // Texture for the spike trap sprites
    private Texture spikeTexture;
    // Distance at which the trap activates when player approaches
    private float triggerRange = 24f;
    // Time in seconds before the trap can be triggered again
    private float resetTime = 2.0f;
    // Current timer for trap reset
    private float resetTimer;
    // Sound effect for trap activation
    private Sound trapAttack;
    // Sound effect for trap reset
    private Sound trapReset;
    // Reference to the main game instance
    private MazeRunnerGame game;
    // Flag to prevent sound effect from playing multiple times
    private boolean trapTriggeredSound = false;
    // Flag to prevent reset sound from playing multiple times
    private boolean trapResetSound = false;
    // Current sound volume level
    private float sound;

    /**
     * Constructs a new spike trap at the specified position.
     * Initializes the trap's texture, animation, and sound effects.
     *
     * @param position The position vector where the trap will be placed
     * @param texturePath The file path to the trap's sprite sheet
     */
    public SpikeTrap(Vector2 position, String texturePath) {
        this.position = position;
        this.isActive = false;
        this.isTriggered = false;
        this.hasDealtDamage = false;
        this.animationTime = 0;
        this.resetTimer = 0;
        this.spikeTexture = new Texture(Gdx.files.internal(texturePath));
        trapAttack = Gdx.audio.newSound(Gdx.files.internal("trap_attack.mp3"));
        trapReset = Gdx.audio.newSound(Gdx.files.internal("trap_reset.mp3"));
        TextureRegion[][] temp = TextureRegion.split(spikeTexture, 32, 32);
        TextureRegion[] frames = new TextureRegion[temp[0].length];
        System.arraycopy(temp[0], 0, frames, 0, temp[0].length);
        this.spikeAnimation = new Animation<>(0.2f, frames);
    }

    /**
     * Updates the trap's state based on player position and time elapsed.
     * Handles trap activation, animation timing, and reset functionality.
     *
     * @param delta Time elapsed since last update in seconds
     * @param playerPosition Current position of the player
     * @param Sound Current volume level for sound effects
     */
    public void update(float delta, Vector2 playerPosition , float Sound) {
        sound = Sound;
        if (isTriggered) {
            animationTime += delta;
            if (animationTime >= spikeAnimation.getAnimationDuration()) {
                isTriggered = false;
                isActive = false;
                // Reset damage flag
                hasDealtDamage = false;
                animationTime = 0;
                resetTimer = resetTime;
            }
        } else {
            resetTimer -= delta;
            if (resetTimer <= 0) {
                resetTimer = 0;
            }

            // Check if the player is near enough to activate the trap
            if (!isActive && playerPosition.dst(position) <= triggerRange) {
                isActive = true;
                // Ensure animation starts
                isTriggered = true;
                // Reset animation time
                animationTime = 0;
            }
        }
    }

    /**
     * Renders the trap's current animation frame.
     * Handles the playing of sound effects at appropriate animation frames.
     *
     * @param batch SpriteBatch used for rendering the trap
     */
    public void render(SpriteBatch batch) {
        TextureRegion currentFrame;

        if (isActive || isTriggered) {
            currentFrame = spikeAnimation.getKeyFrame(animationTime, false);
        } else {
            currentFrame = spikeAnimation.getKeyFrame(0, false);
        }
        if(spikeAnimation.getKeyFrameIndex(animationTime) == 6 && !trapTriggeredSound) {
            trapAttack.play(sound);
            trapTriggeredSound = true;
            trapResetSound = false;
        }
        if (spikeAnimation.getKeyFrameIndex(animationTime) == 12 && !trapResetSound)
        {
            trapReset.play(sound);
            trapTriggeredSound = false;
            trapResetSound = true;
        }

        batch.draw(currentFrame, position.x, position.y, 16, 16);
    }


    /**
     * Sets whether the trap has dealt damage in its current activation.
     *
     * @param hasDealtDamage True if damage has been dealt, false otherwise
     */
    public void setHasDealtDamage(boolean hasDealtDamage) {
        this.hasDealtDamage = hasDealtDamage;
    }

    /**
     * Checks if the player is currently in contact with an active trap.
     * The trap is considered dangerous between animation frames 7 and 12.
     *
     * @param playerPosition Current position of the player
     * @return True if player is in contact with active trap spikes, false otherwise
     */
    public boolean isPlayerOnTrap(Vector2 playerPosition) {
        Rectangle trapBounds = new Rectangle(position.x, position.y, 16, 16);
        Rectangle playerBounds = new Rectangle(playerPosition.x, playerPosition.y, 4, 6);

        if (trapBounds.overlaps(playerBounds) && spikeAnimation.getKeyFrameIndex(animationTime) >= 7 && !hasDealtDamage && spikeAnimation.getKeyFrameIndex(animationTime) <= 12) {
            hasDealtDamage = false;
            return true;
        }
        return false;
    }

    /**
     * Disposes of the trap's resources.
     * Should be called when the trap is no longer needed to prevent memory leaks.
     */
    public void dispose() {
        spikeTexture.dispose();
    }
}
