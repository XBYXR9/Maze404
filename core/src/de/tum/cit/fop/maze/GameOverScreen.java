package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * Represents the Game Over screen displayed when the player loses the game.
 * <p>
 * This class manages the rendering of the Game Over background, displays UI elements
 * such as the title and buttons (Retry and Exit to Main Menu), and handles user interactions
 * with these buttons.
 * </p>
 *
 * <p>
 * The Game Over screen allows the player to retry the current level or exit to the main menu.
 * It plays a button sound effect when the buttons are interacted with.
 * </p>
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */

public class GameOverScreen implements Screen {
    // Reference to the main game class
    private MazeRunnerGame game;
    // Stage for managing UI elements.
    private Stage stage;
    // Background texture for the Game Over screen.
    private Texture backgroundTexture;
    // Array of level file names.
    private final String[] levels = {"level-1.tmx", "level-2.tmx", "level-3.tmx", "level-4.tmx", "level-5.tmx"};
    // The index of the current level that was played
    private int level;
    // Sound effect played when buttons are interacted with.
    private Sound Button;

    /**
     * Constructs a new {@code GameOverScreen} with the specified game reference and current level.
     *
     * @param game          Reference to the main game class.
     * @param currentLevel  The index of the current level that was being played.
     */
    public GameOverScreen(MazeRunnerGame game, int currentLevel) {
        this.game = game;
        this.level = currentLevel;

        // Initialize the stage with a screen viewport and the game's sprite batch
        stage = new Stage(new ScreenViewport(), game.getSpriteBatch());

        // Load the background texture for the Game Over screen
        backgroundTexture = new Texture(Gdx.files.internal("levelsbackground.png"));
        // Load the button sound effect
        Button = Gdx.audio.newSound(Gdx.files.internal("button.mp3"));
        // Setup UI elements on the stage
        setupUI();
    }

    /**
     * Sets up the UI elements for the Game Over screen.
     * <p>
     * This method creates and configures the title label, Retry button, and Exit button.
     * It adds these elements to a table for layout management and assigns event listeners to the buttons.
     * </p>
     */
    private void setupUI() {
        // Create a table for organizing UI elements
        Table table = new Table();
        // Make the table fill the entire screen
        table.setFillParent(true);
        // Add the table to the stage
        stage.addActor(table);

        //  Create a title label with the text "Game Over"
        Label titleLabel = new Label("Game Over", game.getSkin(), "title");
        // Add the title label to the table with padding and move to the next row
        table.add(titleLabel).padBottom(50).row();

        // Create a Retry button
        TextButton retryButton = new TextButton("Retry", game.getSkin());
        // Add the Retry button to the table with padding and move to the next row
        table.add(retryButton).pad(10).row();

        // Create an Exit to Main Menu button
        TextButton exitButton = new TextButton("Exit to Main Menu", game.getSkin());
        // Add the Exit button to the table with padding
        table.add(exitButton).pad(10);

        // Add a listener to handle Retry button clicks
        retryButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                // Play button sound
                Button.play(game.getSFXsound());
                // Restart the current level
                game.goToGame(levels[level], level);
            }
        });

        // Add a listener to handle Exit button clicks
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
     * Renders the Game Over screen.
     * <p>
     * This method clears the screen, draws the background texture, and renders the UI elements on the stage.
     * </p>
     *
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {
        // Clear the screen with the default color (black)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Begin drawing with the game's sprite batch
        game.getSpriteBatch().begin();
        // Draw the background texture to cover the entire screen
        game.getSpriteBatch().draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        // End drawing
        game.getSpriteBatch().end();

        // Update and draw the stage (which contains UI elements)
        stage.act(delta);
        stage.draw();
    }

    /**
     * Updates the viewport when the screen is resized.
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
     * This method is not used in the Game Over screen.
     * </p>
     */
    @Override
    public void pause() {
        // Not used in Game Over screen
    }

    /**
     * Resumes the game from a paused state.
     * <p>
     * This method is not used in the Game Over screen.
     * </p>
     */
    @Override
    public void resume() {
        // Not used in Game Over screen
    }

    /**
     * Disposes of the screen's resources.
     * <p>
     * This method disposes of the stage and background texture to free up resources.
     * </p>
     */
    @Override
    public void dispose() {
        // Dispose of the stage and its actors
        stage.dispose();
        // Dispose of the background texture
        backgroundTexture.dispose();
        Button.dispose(); // Dispose of the button sound effect
    }
}
