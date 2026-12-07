package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.ScreenViewport;


/**
 * Represents the Loading screen displayed when transitioning between levels.
 * <p>
 * The {@code LoadingScreen} class manages the loading animation and progress bar,
 * providing visual feedback to the player during level transitions. It handles
 * rendering the loading background, updating the progress bar, and navigating
 * to the appropriate next screen once loading is complete.
 * </p>
 *
 * <p>
 * Additionally, it differentiates between standard levels and tutorial sections,
 * directing the player accordingly based on the {@code Tutorial} flag.
 * </p>
 *
 * @see MazeRunnerGame
 * @see GameScreen
 * @see TutorialScreen
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class LoadingScreen implements Screen {
    //Reference to the main game class.
    private final MazeRunnerGame game;
    // Stage managing UI elements.
    private final Stage stage;
    // Background texture for the Loading screen.
    private final Texture loadingBackground;
    // ProgressBar indicating the loading progress.
    private final ProgressBar progressBar;
    // Current progress value (ranges from 0.0 to 1.0).
    private float progress;
    // Label displaying the loading text.
    private Label loadingLabel;
    // File name of the level to be loaded.
    private String Level;
    // Index code of the level to be loaded.
    private int levelcode;
    // Flag indicating whether the level to be loaded is a tutorial.
    boolean Tutorial = false;

    /**
     * Constructs a new {@code LoadingScreen} instance.
     *
     * @param game        Reference to the main game class.
     * @param levelFile   The file name of the level to be loaded.
     * @param level       The index code of the level to be loaded.
     * @param Tutorial  {@code true} if the level is a tutorial; {@code false} otherwise.
     */
    public LoadingScreen(MazeRunnerGame game ,String levelFile ,int level , boolean Tutorial) {
        this.game = game;
        // Initialize the stage with a ScreenViewport and the game's SpriteBatch
        stage = new Stage(new ScreenViewport());
        // Retrieve the ProgressBar style from the skin
        Skin skin = new Skin(Gdx.files.internal("craft/craftacular-ui.json"));
        this.Level = levelFile;
        this.levelcode = level;
        // Load the loading background texture
        loadingBackground = new Texture("levelsbackground.png");
        this.Tutorial = Tutorial;


        ProgressBar.ProgressBarStyle progressBarStyle = skin.get("default-horizontal", ProgressBar.ProgressBarStyle.class);
        // Initialize the progress bar with range 0 to 1 and step size 0.01
        progressBar = new ProgressBar(0, 1, 0.01f, false, progressBarStyle);
        // Set the size of the progress bar
        progressBar.setSize(400, 30);
        // Position the progress bar at the center-bottom of the screen
        progressBar.setPosition((Gdx.graphics.getWidth() - progressBar.getWidth()) / 2,
                Gdx.graphics.getHeight() / 2 - 50);;
        // Create and add the loading label
        loadingLabel = new Label("Loading...", game.getSkin());
        // Create a table for organizing UI elements
        Table table = new Table();
        // Make the table fill the entire screen
        table.setFillParent(true);
        // Center the table's contents
        table.center();
        // Add with padding and move to the next row
        table.add(loadingLabel).padBottom(55).row();
        // Add the progress bar to the stage
        stage.addActor(progressBar);
        // Add the table to the stage
        stage.addActor(table);
        progress = 0; // Initial progress
    }

    /**
     * Renders the Loading screen.
     * <p>
     * This method clears the screen, updates the loading progress,
     * renders the loading background, and draws the stage containing UI elements.
     * Once loading is complete, it navigates to the appropriate next screen.
     * </p>
     *
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {
        // Clear the screen with the default color (black)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Update the loading progress
        progress += delta * 0.15f;
        progressBar.setValue(progress);

        // Check if loading is complete
        if (progress >= 1) {
            if(!Tutorial) {
                // Navigate to the selected level
                game.goToGame(Level, levelcode);
            }
            else {
                // Navigate to the TutorialScreen
                game.setScreen(new de.tum.cit.fop.maze.TutorialScreen(game));
            }
        }
        // Begin drawing the loading background
        stage.getBatch().begin();
        stage.getBatch().draw(loadingBackground, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        // Update and draw the stage (which contains UI elements)
        stage.getBatch().end();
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
        // Reposition the progress bar based on the new screen size
        progressBar.setPosition((width - progressBar.getWidth()) / 2,
                (height / 2) - 50);
    }

    /**
     * Disposes of the screen's resources.
     * <p>
     * This method disposes of the stage, background texture, and button sound
     * to free up resources and prevent memory leaks.
     * </p>
     */
    @Override
    public void dispose() {
        // Dispose of the stage and its actors
        stage.dispose();
        // Dispose of the loading background texture
        loadingBackground.dispose();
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

    }

    /**
     * Pauses the game.
     * <p>
     * This method is not used in the Loading screen but is required by the {@link Screen} interface.
     * </p>
     */
    @Override
    public void pause() {
        // Not used, but required by Screen interface
    }

    /**
     * Resumes the game from a paused state.
     * <p>
     * This method is not used in the Loading screen but is required by the {@link Screen} interface.
     * </p>
     */
    @Override
    public void resume() {
        // Not used, but required by Screen interface
    }
}
