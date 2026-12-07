package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * The SettingsScreen class is responsible for displaying and managing the game's settings menu.
 * <p>
 * It allows players to adjust sound effects (SFX) and music volumes, toggle music muting,
 * and navigate back to the previous menu. The class extends the LibGDX {@link Screen} interface
 * and utilizes Scene2D for UI management.
 * </p>
 *
 * <p>
 * The settings adjustments made by the player are reflected in the {@link MazeRunnerGame}
 * class, ensuring that changes persist throughout the game's lifecycle.
 * </p>
 *
 * @see MazeRunnerGame
 * @see Screen
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class SettingsScreen implements Screen {
    // Reference to the main game class.
    private final MazeRunnerGame game;
    // Stage managing UI elements.
    private final Stage stage;
    // Background texture for the Settings screen
    private final Texture backgroundTexture;
    // SpriteBatch used for rendering background textures.
    private final SpriteBatch batch;
    // Sound effect played when interacting with buttons.
    private Sound Button;

    /**
     * Constructs a new {@code SettingsScreen} instance.
     * <p>
     * It initializes the stage, loads textures and sound effects, sets up the camera and viewport,
     * and configures UI elements such as sliders and buttons.
     * </p>
     *
     * @param game Reference to the main game class, used to access global resources and methods.
     */
    public SettingsScreen(MazeRunnerGame game) {
        this.game = game;
        // Load the button sound effect
        Button = Gdx.audio.newSound(Gdx.files.internal("button.mp3"));
        // Initialize the camera with a zoom level
        OrthographicCamera camera = new OrthographicCamera();
        camera.zoom = 1.5f;
        // Initialize the stage with a ScreenViewport and the game's
        stage = new Stage(new ScreenViewport());
        // Load the background texture
        backgroundTexture = new Texture("settings_background.png");
        // Initialize the SpriteBatch for drawing textures if needed
        batch = new SpriteBatch();

        // Create a table for organizing UI elements
        Table table = new Table();
        // Make the table fill the entire screen
        table.setFillParent(true);
        // Add the table to the stage
        stage.addActor(table);

        // Add with padding and move to the next row
        table.add(new Label("Settings", game.getSkin(), "title")).padBottom(50).row();

        // Create and add the SFX Volume label and slider
        Label SFXvolumeLabel = new Label("SFX Volume", game.getSkin());
        Slider SFXvolumeSlider = new Slider(0, 1, 0.1f, false, game.getSkin());
        // Initialize slider with current SFX volume
        SFXvolumeSlider.setValue(game.getVolume());
        SFXvolumeSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // Play button sound effect
                Button.play(game.getSFXsound());
                // Update SFX volume in the game
                game.setSFX(SFXvolumeSlider.getValue());
            }
        });
        // Add label with padding
        table.add(SFXvolumeLabel).padBottom(10).row();
        // Add slider with width and padding
        table.add(SFXvolumeSlider).width(300).padBottom(30).row();
        // Create and add the Music Volume label and slider
        Label volumeLabel = new Label("Music Volume", game.getSkin());
        Slider volumeSlider = new Slider(0, 1, 0.1f, false, game.getSkin());
        // Initialize slider with current music volume
        volumeSlider.setValue(game.getVolume());
        volumeSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // Play button sound effect
                Button.play(game.getSFXsound());
                // Update music volume in the game
                game.setVolume(volumeSlider.getValue());
            }
        });
        // Add label with padding
        table.add(volumeLabel).padBottom(10).row();
        // Add slider with width and padding
        table.add(volumeSlider).width(300).padBottom(30).row();

        // Create and add the Music Mute label and checkbox
        Label muteLabel = new Label("Mute Music", game.getSkin());
        CheckBox muteCheckBox = new CheckBox("", game.getSkin());
        // Initialize checkbox with current mute state
        muteCheckBox.setChecked(game.isMusicMuted());
        muteCheckBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // Play button sound effect
                Button.play(game.getSFXsound());
                // Toggle music muting in the game
                game.setMusicMuted(muteCheckBox.isChecked());
            }
        });
        // Add label with padding
        table.add(muteLabel).padBottom(10).row();
        // Add checkbox with padding
        table.add(muteCheckBox).padBottom(30).row();

        // Create and add the Back button to return to the previous menu
        TextButton BackButton = new TextButton("Back", game.getSkin());
        // Add button with width and padding
        table.add(BackButton).width(500).padBottom(10).row();
        // Add a listener to handle Back button clicks
        BackButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // If game is paused, return to pause menu
                if (game.getScreen() instanceof GameScreen) {
                    // Play button sound effect
                    Button.play(game.getSFXsound());
                    // Determine the previous screen and navigate back accordingly
                    GameScreen gameScreen = (GameScreen) game.getScreen();
                    // Disable settings mode
                    gameScreen.setSettingsMode(false);
                    // Return control to the pause menu
                    Gdx.input.setInputProcessor(gameScreen.getPauseStage());
                }else if(game.getScreen() instanceof TutorialScreen) {
                    Button.play(game.getSFXsound());
                    TutorialScreen tutorialScreen = (TutorialScreen) game.getScreen();
                    // Disable settings mode
                    tutorialScreen.setSettingsMode(false);
                    // Return control to the pause menu
                    Gdx.input.setInputProcessor(tutorialScreen.getPauseStage());
                }
                else {
                    Button.play(game.getSFXsound());
                    // Navigate back to the main menu if not within a game or tutorial
                    game.setScreen(new MenuScreen(game));
                }
            }
        });
    }

    /**
     * Renders the Settings screen.
     * <p>
     * This method clears the screen, draws the background texture,
     * and renders UI elements managed by the stage.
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
        // Cap the delta time to prevent large jumps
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
     * This method is not used in the Settings screen but is required by the {@link Screen} interface.
     * </p>
     */
    @Override
    public void pause() {
        // Not used, but required by Screen interface
    }

    /**
     * Resumes the game from a paused state.
     * <p>
     * This method is not used in the Settings screen but is required by the {@link Screen} interface.
     * </p>
     */
    @Override
    public void resume() {
        // Not used, but required by Screen interface
    }

    /**
     * Disposes of the screen's resources.
     * <p>
     * This method disposes of the stage, background texture, SpriteBatch, and sound effects
     * to free up resources and prevent memory leaks.
     * </p>
     */
    @Override
    public void dispose() {
        // Dispose of the stage and its actors
        stage.dispose();
        // Dispose of the background texture
        backgroundTexture.dispose();
        // Dispose of the SpriteBatch
        batch.dispose();
    }

    /**
     * Retrieves the Stage managing the UI elements of this Settings screen.
     * <p>
     * This method provides access to the Stage for handling further UI interactions or modifications.
     * </p>
     *
     * @return The {@link Stage} instance associated with this screen.
     */
    public Stage getStage() {
        return stage;
    }
}