package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * Represents the Levels Selection screen in the Maze Runner game.
 * <p>
 * The {@code LevelsScreen} class allows players to select from available levels.
 * It displays a background image, a title, buttons for each level,
 * and a back button to return to the main menu.
 * </p>
 *
 * <p>
 * Players can choose to start a level, retry the current level, or exit to the main menu.
 * Sound effects are played when interacting with buttons to enhance user experience.
 * </p>
 *
 * @see MazeRunnerGame
 * @see MenuScreen
 * @see LoadingScreen
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class LevelsScreen implements Screen {
    // Reference to the main game class.
    private final MazeRunnerGame game;
    // Stage managing UI elements
    private final Stage stage;
    // Background texture for the Levels Selection screen.
    private final Texture backgroundTexture;
    // Array of level file names.
    private final String[] levels = {"level-1.tmx", "level-2.tmx", "level-3.tmx" ,"level-4.tmx" , "level-5.tmx"};
    // Reference to the GameScreen used to start levels.
    private GameScreen gameScreen;
    // Sound effect played when interacting with buttons.
    private Sound Button;

    /**
     * Constructs a new {@code LevelsScreen} instance.
     *
     * @param game Reference to the main game class.
     */
    public LevelsScreen(MazeRunnerGame game) {
        this.game = game;

        // Initialize the stage with a ScreenViewport and the game's SpriteBatch
        stage = new Stage(new ScreenViewport());
        //  // Load the background texture
        backgroundTexture = new Texture("settings_background.png");
        // Load the button sound effect
        Button = Gdx.audio.newSound(Gdx.files.internal("button.mp3"));
        // Create a table for organizing UI elements
        Table table = new Table();
        // Make the table fill the entire screen
        table.setFillParent(true);
        // Add the table to the stage
        stage.addActor(table);

        // Create and add the title label
        Label titleLabel = new Label("Select Level", game.getSkin(), "title");
        // Add with padding and move to the next row
        table.add(titleLabel).padBottom(50).row();

        // Create 5 buttons for levels. Create and add level selection buttons
        for (int i = 0; i <= 4; i++) {
            // Use a final variable to pass into the listener
            final int level = i + 1;
            TextButton levelButton = new TextButton("Level " + level, game.getSkin());
            levelButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    // Play button sound
                    Button.play(game.getSFXsound());
                    // Start the selected level
                    startLevel(level - 1);
                }
            });
            // Add with width and padding
            table.add(levelButton).width(300).padBottom(20).row();
        }

        // Create and add the back button to return to the main menu
        TextButton backButton = new TextButton("Back", game.getSkin());
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // Play button sound
                Button.play(game.getSFXsound());
                // Navigate back to the main menu
                game.setScreen(new MenuScreen(game));
            }
        });
        // Add with width and top padding
        table.add(backButton).width(300).padTop(50);
    }

    /**
     * Starts the specified level by navigating to the LoadingScreen.
     *
     * @param level The index of the level to start.
     */    private void startLevel(int level) {
        // Disable current input processor
        Gdx.input.setInputProcessor(null);
        // Navigate to LoadingScreen
        game.setScreen(new LoadingScreen(game,levels[level] , level, false));
    }

    /**
     * Renders the Levels Selection screen.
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
        // Begin drawing with the game's SpriteBatch
        stage.getBatch().begin();
        // Draw the background texture to cover the entire screen
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        stage.getBatch().draw(backgroundTexture, 0, 0, screenWidth, screenHeight);
        // End drawing
        stage.getBatch().end();
        // Update and draw the stage (which contains UI elements)
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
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

    }

    /**
     * Pauses the game.
     * <p>
     * This method is not used in the Levels Selection screen but is required by the {@link Screen} interface.
     * </p>
     */
    @Override
    public void pause() {
        // Not used, but required by Screen interface
    }

    /**
     * Resumes the game from a paused state.
     * <p>
     * This method is not used in the Levels Selection screen but is required by the {@link Screen} interface.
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
        // Dispose of the background texture
        backgroundTexture.dispose();

    }
}
