package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * Represents the Level Completion screen displayed upon successfully completing a level.
 * <p>
 * The {@code LevelCompletionScreen} class manages the rendering of stars based on the player's performance,
 * displays the time taken to complete the level, and provides navigation options such as proceeding to the next level,
 * retrying the current level, or exiting to the main menu.
 * </p>
 *
 * <p>
 * It handles user interactions with UI elements like buttons and plays corresponding sound effects.
 * </p>
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class LevelCompletionScreen implements Screen {
    // Reference to the main game class.
    private MazeRunnerGame game;
    // Stage managing UI elements.
    private Stage stage;
    // Texture representing a full star. Texture representing an empty star.
    private Texture fullStar, emptyStar;
    // SpriteBatch used for rendering textures.
    private SpriteBatch batch;
    // The player's star rating for the completed level.
    private int starRating;
    // The index of the current level that was completed.
    private int level;
    // Background texture for the Level Completion screen.
    private Texture backgroundTexture;
    // Array of level file names.
    private final String[] levels = {"level-1.tmx", "level-2.tmx", "level-3.tmx" ,"level-4.tmx" , "level-5.tmx"};
    // The time taken by the player to complete the level
    private String time;
    // Sound effect played when buttons are interacted with.
    private Sound Button;


    /**
     * Constructs a new {@code LevelCompletionScreen} instance with the specified parameters.
     *
     * @param game        Reference to the main game class.
     * @param starRating  The star rating achieved by the player for the level.
     * @param currentLevel The index of the level that was completed.
     * @param time        The time taken by the player to complete the level.
     */
    public LevelCompletionScreen(MazeRunnerGame game, int starRating, int currentLevel, String time) {
        this.game = game;
        this.starRating = starRating;
        this.level = currentLevel;
        this.batch = game.getSpriteBatch();
        this.time = time;
        // Initialize the stage with a ScreenViewport and the game's SpriteBatch
        stage = new Stage(new ScreenViewport(), batch);
        // Load star textures
        fullStar = new Texture(Gdx.files.internal("full_star.png"));
        emptyStar = new Texture(Gdx.files.internal("empty_star.png"));
        // Load the background texture
        backgroundTexture = new Texture(Gdx.files.internal("levelsbackground.png"));
        // Load the button sound effect
        Button = Gdx.audio.newSound(Gdx.files.internal("button.mp3"));
        // Setup UI elements on the stage
        setupUI();
    }

    /**
     * Sets up the UI elements for the Level Completion screen.
     * <p>
     * This method creates and configures the level completion title, star ratings,
     * and navigation buttons (Next Level, Retry, Exit to Main Menu). It also
     * assigns event listeners to the buttons to handle user interactions.
     * </p>
     */
    private void setupUI() {
        // Create a table for organizing UI elements
        Table table = new Table();
        // Make the table fill the entire screen
        table.setFillParent(true);
        // Add the table to the stage
        stage.addActor(table);
        // Add padding above the stars
        table.add(new Label(time, game.getSkin(), "default")).padBottom(20).row();
        table.padTop(30);
        // Create a table for star ratings
        Table starsTable = new Table();
        for (int i = 0; i < 3; i++) {
            if (i < starRating) {
                // Player achieved this star. Set size and padding
                starsTable.add(new Image(fullStar)).pad(15).size(128, 128);
            } else {
                // Player did not achieve this star
                starsTable.add(new Image(emptyStar)).pad(15).size(128, 128);
            }
        }

        // Add the stars table with padding and move to the next row
        table.add(starsTable).padBottom(20).row();
        // Create navigation buttons
        TextButton nextLevelButton = new TextButton("Next Level", game.getSkin());
        TextButton RetryLevelButton = new TextButton("Retry", game.getSkin());
        TextButton exitButton = new TextButton("Exit to Main Menu", game.getSkin());

        // Add buttons to the main table with padding
        table.add(nextLevelButton).pad(10).row();
        table.add(RetryLevelButton).pad(10).row();
        table.add(exitButton).pad(10);

        // Add listeners for the Next Level button
        nextLevelButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                // Play button sound
                Button.play(game.getSFXsound());
                if (level != 6) {
                    // Proceed to the next level
                    game.goToGame(levels[level] , level);
                } else {
                    // No more levels; return to the main menu
                    game.goToMenu();
                }
            }
        });
        // Add listeners for the Retry Level button
        RetryLevelButton.addListener(new ChangeListener() {
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor)
            {
                // Play button sound
                Button.play(game.getSFXsound());
                // Retry the current level
                game.goToGame(levels[(level-1)], (level-1));
            }
        });
        // Add listeners for the Exit button
        exitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                // Play button sound
                Button.play(game.getSFXsound());
                // Navigate back to the main menu
                game.goToMenu();
            }
        });
    }

    /**
     * Renders the Level Completion screen.
     * <p>
     * This method clears the screen, draws the background texture,
     * and renders the UI elements on the stage.
     * </p>
     *
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {
        // Clear the screen with the default color (black)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        // Begin drawing with the game's SpriteBatch
        batch.begin();
        // Draw the background texture to cover the entire screen
        batch.draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        // End drawing
        batch.end();
        // Update and draw the stage (which contains UI elements)
        stage.act(delta);
        stage.draw();
    }

    /**
     * Updates the viewport dimensions when the screen is resized.
     *
     * @param width  The new width of the screen in pixels.
     * @param height The new height of the screen in pixels.
     */
    @Override
    public void resize(int width, int height) {
        // Update the stage's viewport to the new size
        stage.getViewport().update(width, height, true);
    }

    /**
     * Called when this screen becomes the current screen for a {@link MazeRunnerGame}.
     * <p>
     * Sets the input processor to this screen's stage to handle user input.
     * </p>
     */
    @Override
    public void show() {
        // Set input processor to the stage for handling UI interactions
        Gdx.input.setInputProcessor(stage);
    }

    /**
     * Called when this screen is no longer the current screen for a {@link MazeRunnerGame}.
     * <p>
     * Resets the input processor to null to stop handling user input.
     * </p>
     */
    @Override
    public void hide() {
        // Reset input processor to default
        Gdx.input.setInputProcessor(null);
    }

    /**
     * Pauses the game.
     * <p>
     * This method is not used in the Level Completion screen but is required by the {@link Screen} interface.
     * </p>
     */
    @Override
    public void pause() {
        // Not used, but required by Screen interface
    }

    /**
     * Resumes the game from a paused state.
     * <p>
     * This method is not used in the Level Completion screen but is required by the {@link Screen} interface.
     * </p>
     */
    @Override
    public void resume() {
        // Not used, but required by Screen interface
    }

    /**
     * Disposes of the screen's resources.
     * <p>
     * This method disposes of the stage, star textures, background texture, and button sound
     * to free up resources and prevent memory leaks.
     * </p>
     */
    @Override
    public void dispose() {
        // Dispose of the stage and its actors
        stage.dispose();
        // Dispose of the full star texture
        fullStar.dispose();
        // Dispose of the empty star texture
        emptyStar.dispose();
        // Dispose of the background
        backgroundTexture.dispose();
        // Dispose of the button sound effect
        Button.dispose();
    }
}
