package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.viewport.FitViewport;


/**
 * Represents the Heads-Up Display (HUD) for the Maze Runner game.
 * <p>
 * The {@code HUD} class manages the game's user interface elements, including
 * health indicators, shields, collected keys, timers, level names, and directional
 * indicators like arrows pointing towards objectives.
 * </p>
 *
 * <p>
 * It handles rendering of these UI elements, updating their states based on game events,
 * and managing animations and visual feedback such as fading messages.
 * </p>
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class HUD {
    // The stage managing UI actors.
    private Stage stage;
    // The skin used for UI styling.
    private Skin skin;
    // Texture for the escape button icon.
    private Texture escButton;
    // Textures for heart indicators representing full, half, and empty states.
    private Texture Heart_Full;
    private Texture Heart_Half;
    private Texture Heart_Empty;
    //Current health value (ranges from 0.0 to 3.0).
    private float health = 3.0f;
    // Maximum health value.
    private final int MAX_HEALTH = 3;
    //The SpriteBatch used for rendering textures.
    private SpriteBatch batch;
    // Timer tracking the elapsed time since the game started.
    private float elapsedTime = 0f;
    // Label displaying the game's timer.
    private Label timerLabel;
    // Texture for the key icon representing collected keys.
    private Texture keyIcon;
    // Number of keys collected by the player.
    private int collectedKeys = 0;
    // Font used for displaying the number of keys collected
    private BitmapFont keyFont;
    // Name of the current level being displayed.
    private String levelName = "";
    // Duration (in seconds) the level name is displayed.
    private float levelNameDisplayTime = 2.0f;
    // Font used for displaying the level name and fade messages.
    private BitmapFont levelFont;
    // Current alpha (transparency) value for the level name display.
    private float levelNameAlpha = 2.0f;
    // Time since the level name started fading.
    private float fadeStartTime = 1.0f;
    // Speed at which the level name fades in and out.
    private float fadeSpeed = 0.9f;
    // Timer for the level name fade effect.
    private float levelNameTimer = 2.0f;
    // Maximum shield value
    private final int MAX_SHIELD = 3;
    // Current shield value (ranges from 0.0 to MAX_SHIELD).
    private float shield = 0.0f;
    // Textures for shield indicators representing full, half, and empty states.
    private Texture Shield_Full, Shield_Half, Shield_Empty;
    // Texture for the arrow indicator pointing towards objectives.
    private Texture arrowTexture;
    // Current position of the arrow indicator on the screen.
    private Vector2 arrowPosition;
    // Current position of the player in the game world.
    private Vector2 playerPosition;
    // Position of the door (objective) in the game world.
    private Vector2 doorPosition;
    // Target position the arrow should point towards.
    private Vector2 arrowTarget;
    // Message displayed during fade effects.
    private String fadeMessage = "";
    //  Current alpha (transparency) value for the fade message.
    private float fadeMessageAlpha = 0.0f;
    // Timer tracking the elapsed time for the fade message.
    private float fadeMessageTimer = 0.0f;
    //Total duration (in seconds) for the fade message display.
    private float fadeMessageDuration = 3.0f;


    /**
     * Constructs a new {@code HUD} instance with the specified SpriteBatch and positions.
     *
     * @param batch          The SpriteBatch used for rendering HUD elements.
     * @param playerPosition The initial position of the player in the game world.
     * @param doorPosition   The initial position of the door (objective) in the game world.
     */
    public HUD(SpriteBatch batch, Vector2 playerPosition, Vector2 doorPosition) {
        this.batch = batch;
        this.arrowTexture = new Texture("arrow.png");
        this.playerPosition = playerPosition;
        this.doorPosition = doorPosition;
        // Initialize the stage with a FitViewport and the provided SpriteBatch
        stage = new Stage(new FitViewport(800, 600), batch);
        // Load the UI skin for styling
        skin = new Skin(Gdx.files.internal("craft/craftacular-ui.json"));
        // Initialize and scale the level font
        levelFont = new BitmapFont();
        levelFont.getData().setScale(2);
        // Load the escape button texture
        escButton = new Texture(Gdx.files.internal("esc.png"));
        // Initialize the timer label with default text and skin
        timerLabel = new Label("0:00", skin);
        // Position the timer label near the top-left corner
        timerLabel.setPosition(10, stage.getViewport().getWorldHeight() - 70);
        // Add the timer label to the stage
        stage.addActor(timerLabel);

        // Load heart textures representing different health states
        Heart_Full = new Texture(Gdx.files.internal("heart_full.png"));
        Heart_Half = new Texture(Gdx.files.internal("heart_half.png"));
        Heart_Empty = new Texture(Gdx.files.internal("heart_empty.png"));
        // Load shield textures representing different shield states
        Shield_Full = new Texture(Gdx.files.internal("full_shield.png"));
        Shield_Half = new Texture(Gdx.files.internal("half_shield.png"));
        Shield_Empty = new Texture(Gdx.files.internal("empty_shield.png"));
        // Load the key icon texture
        keyIcon = new Texture(Gdx.files.internal("key.png"));
        // Initialize the font used for displaying the number of keys
        keyFont = new BitmapFont();
    }

    /**
     * Sets the number of keys collected by the player.
     *
     * @param keys The number of keys collected.
     */
    public void setCollectedKeys(int keys) {
        this.collectedKeys = keys;
    }

    /**
     * Sets a fade message to be displayed on the HUD.
     *
     * @param message  The message to display.
     * @param duration The duration (in seconds) the message should be displayed.
     */
    public void setFadeMessage(String message, float duration) {
        this.fadeMessage = message;
        this.fadeMessageDuration = duration;
        this.fadeMessageTimer = duration;
        this.fadeMessageAlpha = 0.0f;
    }

    /**
     * Updates the viewport dimensions when the screen is resized.
     *
     * @param width  The new width of the screen in pixels.
     * @param height The new height of the screen in pixels.
     */
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    /**
     * Updates the target position for the arrow indicator.
     *
     * @param target The new target position the arrow should point towards.
     */
    public void updateArrowTarget(Vector2 target) {
        this.arrowTarget = target;
    }

    /**
     * Updates the HUD state each frame.
     * <p>
     * This method updates elapsed time, level name fade effects, damage cooldown timers,
     * and progresses animations. It also updates the stage actors.
     * </p>
     */
    public void update() {
        // Increment elapsed time
        elapsedTime += Gdx.graphics.getDeltaTime();
        // Update and format the timer label text
        int minutes = (int) (elapsedTime / 60);
        int seconds = (int) (elapsedTime % 60);
        timerLabel.setText(String.format("%d:%02d", minutes, seconds));
        // Update level name opacity based on the timer
        if (levelNameTimer > 0) {
            levelNameTimer -= Gdx.graphics.getDeltaTime();
        }
        if (levelNameTimer <= fadeStartTime && levelNameAlpha > 0) {
            levelNameAlpha -= fadeSpeed * Gdx.graphics.getDeltaTime();
            if (levelNameAlpha < 0) {
                // Ensure alpha doesn't go below 0
                levelNameAlpha = 0;
            }
        }
        // Update fade message opacity
        if (fadeMessageTimer > 0) {
            fadeMessageTimer -= Gdx.graphics.getDeltaTime();
            if (fadeMessageTimer > fadeMessageDuration / 2) {
                fadeMessageAlpha = Math.min(1.0f, fadeMessageAlpha + fadeSpeed * Gdx.graphics.getDeltaTime());
            } else {
                fadeMessageAlpha = Math.max(0.0f, fadeMessageAlpha - fadeSpeed * Gdx.graphics.getDeltaTime());
            }
        }
        // Update the stage actors
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
    }

    /**
     * Retrieves the current shield value.
     *
     * @return The current shield value.
     */
    public float getShield() {
        return shield;
    }

    /**
     * Retrieves the elapsed time since the game started.
     *
     * @return The elapsed time in seconds.
     */
    public float getElapsedTime() {
        return elapsedTime;
    }

    /**
     * Sets the name of the current level to be displayed on the HUD.
     *
     * @param name The name of the level.
     */
    public void setLevelName(String name) {
        this.levelName = name;
        this.levelNameTimer = levelNameDisplayTime;
        this.levelNameAlpha = 1f;
    }

    /**
     * Sets the position of the door (objective) in the game world.
     *
     * @param doorPosition The position of the door.
     */
    public void setDoorPosition(Vector2 doorPosition) {
        this.doorPosition = doorPosition;
    }

    /**
     * Sets the player's current position in the game world.
     *
     * @param playerPosition The player's position.
     */
    public void setPlayerPosition(Vector2 playerPosition) {
        this.playerPosition = playerPosition;
    }

    /**
     * Reduces the player's health by the specified amount.
     * <p>
     * If the player has available shields, the shield value is reduced first.
     * Otherwise, the health value is decreased. Health and shield values are clamped
     * to ensure they do not fall below zero.
     * </p>
     *
     * @param amount The amount to reduce the player's health or shield.
     */
    public void reduceHealth(float amount) {
        if (shield > 0) {
            shield -= amount;
            if (shield < 0) shield = 0;
        } else {
            health -= amount;
            if (health < 0) health = 0;
        }
    }

    /**
     * Increases the player's shield by the specified amount.
     * <p>
     * The shield value is clamped to ensure it does not exceed the maximum shield value.
     * </p>
     *
     * @param amount The amount to increase the player's shield.
     */
    public void increaseShield(float amount) {
        shield = Math.min(shield + amount, MAX_SHIELD);
    }

    /**
     * Resets the elapsed game timer to zero.
     */
    public void resetTimer() {
        // Reset the elapsed time
        elapsedTime = 0f;
    }

    /**
     * Retrieves the player's current health.
     *
     * @return The player's health value.
     */
    public float getHealth() {
        return health;
    }

    /**
     * Sets the player's health to the specified value.
     *
     * @param health The new health value.
     */
    public void setHealth(float health) {
        this.health = health;
    }

    /**
     * Draws all HUD elements onto the screen.
     * <p>
     * This includes rendering health hearts, shields, collected keys,
     * the escape button, the timer, the arrow indicator pointing towards objectives,
     * the level name, and any fade messages.
     * </p>
     */
    public void draw() {
        float xPosition = calculateXPositionHeart();
        float yPosition = calculateYPosition();
        // Calculate arrow position based on player and door positions
        arrowPosition = new Vector2(calculateXPosition() / 2 + arrowTexture.getWidth(), yPosition - arrowTexture.getHeight() / 2f);
        float distanceToDoor = playerPosition.dst(doorPosition);
        // Draw HUD stage actors
        stage.draw();

        // Begin SpriteBatch for drawing textures and fonts
        batch.begin();
        float currentX = xPosition;
        // Draw the escape button icon
        batch.draw(escButton, 5, yPosition + 10, 32, 32);
        int fullHearts = (int) health;
        for (int i = 0; i < fullHearts; i++) {
            batch.draw(Heart_Full, currentX, yPosition, 32, 32);
            currentX += 40;
        }

        if (health % 1 != 0) {
            batch.draw(Heart_Half, currentX, yPosition, 32, 32);
            currentX += 40;
        }

        int emptyHearts = MAX_HEALTH - (int) Math.ceil(health);
        for (int i = 0; i < emptyHearts; i++) {
            batch.draw(Heart_Empty, currentX, yPosition, 32, 32);
            currentX += 40;
        }

        // Reset X position for shield rendering
        currentX = xPosition;
        float shieldY = yPosition - 40;
        // Draw shields
        for (int i = 0; i < (int) shield; i++) {
            batch.draw(Shield_Full, currentX, shieldY, 32, 32);
            currentX += 40;
        }

        if (shield % 1 != 0) {
            batch.draw(Shield_Half, currentX, shieldY, 32, 32);
            currentX += 40;
        }

        for (int i = 0; i < MAX_SHIELD - Math.ceil(shield); i++) {
            batch.draw(Shield_Empty, currentX, shieldY, 32, 32);
            currentX += 40;
        }
        update();
        // Draw the key icon and the number of collected keys
        float keyIconX = stage.getViewport().getWorldWidth() - 45;
        float keyIconY = 10;
        batch.draw(keyIcon, keyIconX, keyIconY, 32, 32);
        keyFont.draw(batch, "x" + collectedKeys, keyIconX + 25, keyIconY + 24);
        // Draw the arrow indicator pointing towards the target
        if (arrowTarget != null) {
            float angle = (float) Math.toDegrees(Math.atan2(arrowTarget.y - playerPosition.y, arrowTarget.x - playerPosition.x)) - 90;
            float distanceToTarget = playerPosition.dst(arrowTarget);

            if (distanceToTarget > 55) {
                batch.draw(arrowTexture, arrowPosition.x, arrowPosition.y,
                        arrowTexture.getWidth() / 2f, arrowTexture.getHeight() / 2f,
                        arrowTexture.getWidth(), arrowTexture.getHeight(),
                        2, 2, angle,
                        0, 0, arrowTexture.getWidth(), arrowTexture.getHeight(),
                        false, false);
            }
        }
        // Draw the level name with fading effect
        if (levelNameTimer > 0) {
            levelFont.setColor(1, 1, 1, levelNameAlpha);
            float centerX = stage.getViewport().getWorldWidth() / 2 + 80;
            float centerY = stage.getViewport().getWorldHeight()/ 3 + 40;
            levelFont.draw(batch, levelName, centerX - (levelFont.getRegion().getRegionWidth() / 2f), centerY);
        }
        // Draw fade messages with fading effect
        if (!fadeMessage.isEmpty() && fadeMessageTimer > 0) {
            levelFont.setColor(1, 1, 1, fadeMessageAlpha);
            float centerX = stage.getViewport().getWorldWidth() / 2 + 80;
            float centerY = stage.getViewport().getWorldHeight() / 3 + 40;
            levelFont.draw(batch, fadeMessage, centerX - ((levelFont.getRegion().getRegionWidth() *2.5f) / 2f), centerY);
        }
        // End SpriteBatch
        batch.end();
    }

    /**
     * Calculates the X position for rendering heart indicators.
     *
     * @return The calculated X-coordinate for the hearts.
     */
    private float calculateXPositionHeart() {
        float totalHeartWidth = MAX_HEALTH * 40;
        return stage.getViewport().getWorldWidth() - totalHeartWidth - 10;
    }

    /**
     * Calculates the X position for rendering shield indicators.
     *
     * @return The calculated X-coordinate for the shields.
     */
    private float calculateXPosition(){
        return stage.getViewport().getWorldWidth();
    }

    /**
     * Resets the player's health to maximum.
     */
    public void resetHealth(){
        health = MAX_HEALTH;
    }

    /**
     * Calculates the Y position for rendering heart and shield indicators.
     *
     * @return The calculated Y-coordinate for the hearts and shields.
     */
    private float calculateYPosition() {
        return stage.getViewport().getWorldHeight() - 45;
    }

    /**
     * Retrieves the stage managing the HUD's UI elements.
     *
     * @return The {@link Stage} instance.
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * Resets the player's shield to zero.
     */
    public void resetShield() {
        this.shield = 0;
    }

    /**
     * Retrieves the elapsed game time in a formatted string.
     *
     * @return The elapsed time as a string in "minutes:seconds" format.
     */
    public String getTimeString(){
        int minutes = (int) (elapsedTime / 60);
        int seconds = (int) (elapsedTime % 60);
        return String.format("%d:%02d", minutes, seconds);
    }


    /**
     * Disposes of the HUD's resources.
     * <p>
     * This method disposes of the stage, skin, heart textures, arrow texture,
     * and other disposable resources to free up memory.
     * </p>
     */
    public void dispose() {
        // Dispose of the stage and its actors
        stage.dispose();
        // Dispose of the skin
        skin.dispose();
        // Dispose of the hearts
        Heart_Full.dispose();
        Heart_Half.dispose();
        Heart_Empty.dispose();
        // Dispose of the arrow texture
        arrowTexture.dispose();
        // Dispose of the level and fade message font
        levelFont.dispose();
        // Dispose of the key icon texture
        keyIcon.dispose();
        // Dispose of the escape button texture
        escButton.dispose();
        // Dispose of the key font
        keyFont.dispose();

    }

    /**
     * Retrieves the maximum health value.
     *
     * @return The maximum health value.
     */
    public int getMAX_HEALTH() {
        return MAX_HEALTH;
    }

    /**
     * Increases the player's health by the specified amount.
     * <p>
     * The health value is clamped to ensure it does not exceed the maximum health.
     * </p>
     *
     * @param amount The amount to increase the player's health.
     */
    public void increaseHealth(float amount) {
        health = Math.min(health + amount, MAX_HEALTH);
    }
}