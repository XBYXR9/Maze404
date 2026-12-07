package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.audio.Sound;

/**
 * The MenuScreen class is responsible for displaying the main menu of the game.
 * <p>
 * It sets up the user interface components such as labels and buttons, handles user interactions,
 * and navigates to other screens based on player input. The main menu allows players to start a new game,
 * begin a tutorial, select different levels, access settings, or exit the game.
 * </p>
 *
 * <p>
 * The class extends the LibGDX {@link Screen} interface and utilizes Scene2D for UI management.
 * </p>
 *
 * @see MazeRunnerGame
 * @see GameScreen
 * @see TutorialScreen
 * @see LevelsScreen
 * @see SettingsScreen
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class MenuScreen implements Screen {
    // Stage managing UI elements.
    private final Stage stage;
    // Background texture for the main menu.
    private final Texture backgroundTexture;
    // SpriteBatch used for drawing the background.
    private final SpriteBatch batch;
    private Table table = new Table(); // Create a table for layout
    // Sound effect played when buttons are interacted with.
    private Sound Button;

    /**
     * Constructs a new {@code MenuScreen} instance.
     * <p>
     * It initializes the stage, loads textures and sound effects, sets up the UI layout,
     * and configures buttons with their respective event listeners.
     * </p>
     *
     * @param game The main game class, used to access global resources and methods.
     */
    public MenuScreen(MazeRunnerGame game) {
        // Initialize the stage with a ScreenViewport and the game's SpriteBatch
        stage = new Stage(new ScreenViewport(), game.getSpriteBatch());

        // Load the background texture making sure this file exists in the assets folder
        backgroundTexture = new Texture("menu_background.png");
        // Load the button sound effect
        Button = Gdx.audio.newSound(Gdx.files.internal("button.mp3"));
        // Initialize the SpriteBatch for drawing the background
        batch = new SpriteBatch();

        // Make the table fill the stage
        table.setFillParent(true);
        // Add the table to the stage
        stage.addActor(table);

        // Create and add the title label. Add with padding and move to the next row
        table.add(new Label("Team 404 Project", game.getSkin(), "title")).padBottom(80).row();

        // Create and add the "Start" button to go to the game screen
        TextButton goToGameButton = new TextButton("Start", game.getSkin());
        // Add with width and padding
        table.add(goToGameButton).width(500).padBottom(10).row();
        // Add a listener to handle "Start" button clicks
        goToGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.input.setInputProcessor(null);
                // Play button sound
                Button.play(game.getSFXsound());
                // Navigate to the LoadingScreen for Level 1
                game.setScreen(new LoadingScreen(game,"Level-1.tmx", 0 ,false));
            }
        });
        // Create and add the "Start Tutorial" button
        TextButton TutorialButton = new TextButton("Start tutorial", game.getSkin());
        // Changed the color of the start tutorial Text to Purple
        TutorialButton.getLabel().setColor(Color.PURPLE);
        // Add with width and padding
        table.add(TutorialButton).width(500).padBottom(10).row();
        // Add a listener to handle "Start Tutorial" button clicks
        TutorialButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.input.setInputProcessor(null);
                // Play button sound
                Button.play(game.getSFXsound());
                // Navigate to the TutorialScreen via LoadingScreen
                game.setScreen(new LoadingScreen(game,"", 1 ,true));
            }
        });
        // Create and add the "Levels" button to go to the levels selection screen
        TextButton Levelsbutton = new TextButton("Levels", game.getSkin());
        // Add with width and padding
        table.add(Levelsbutton).width(500).padBottom(10).row();
        // Add a listener to handle "Levels" button clicks
        Levelsbutton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // Play button sound
                Button.play(game.getSFXsound());
                // Navigate to the LevelsScreen
                game.setScreen(new LevelsScreen(game));
            }
        });
        // Create and add the "Settings" button to go to the settings screen
        TextButton settingsButton = new TextButton("Settings", game.getSkin());
        // Add with width and padding
        table.add(settingsButton).width(500).padBottom(10).row();
        // Add a listener to handle "Settings" button clicks
        settingsButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // Play button sound
                Button.play(game.getSFXsound());
                // Navigate to the SettingsScreen
                game.setScreen(new SettingsScreen(game));
            }
        });
        // Create and add the "Exit" button to exit the game
        TextButton Exitbutton = new TextButton("Exit", game.getSkin());
        // Add with width and padding
        table.add(Exitbutton).width(500).padBottom(10).row();
        // Add a listener to handle "Exit" button clicks
        Exitbutton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // Play button sound
                Button.play(game.getSFXsound());
                // Exit the application
                Gdx.app.exit();
            }
        });
    }


    /**
     * Renders the Menu screen.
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

        // Begin drawing the background
        stage.getBatch().begin();
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        // Draw the background to cover the entire screen
        stage.getBatch().draw(backgroundTexture, 0, 0, screenWidth, screenHeight);
        stage.getBatch().end();

        // Update and draw the stage (which contains UI elements)
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        // Cap the delta time to prevent large jumps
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
     * Disposes of the screen's resources.
     * <p>
     * This method disposes of the stage, background texture, and SpriteBatch
     * to free up resources and prevent memory leaks.
     * </p>
     */
    @Override
    public void dispose() {
        // Dispose of the stage and background texture when screen is disposed
        stage.dispose();
        backgroundTexture.dispose();
        batch.dispose();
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
     * Pauses the game.
     * <p>
     * This method is not used in the Menu screen but is required by the {@link Screen} interface.
     * </p>
     */
    @Override
    public void pause() {
        // Not used, but required by Screen interface
    }

    /**
     * Resumes the game from a paused state.
     * <p>
     * This method is not used in the Menu screen but is required by the {@link Screen} interface.
     * </p>
     */
    @Override
    public void resume() {
        // Not used, but required by Screen interface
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
}