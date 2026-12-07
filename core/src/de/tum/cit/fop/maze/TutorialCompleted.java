package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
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
 * Represents the completion screen shown after finishing the tutorial level.
 * Displays the player's performance with star rating, completion time,
 * and provides options to replay or return to the main menu.
 * Implements the Screen interface for libGDX screen management.
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class TutorialCompleted implements Screen {
    // Reference to the main game instance
    private MazeRunnerGame game;
    // Stage for managing UI elements
    private Stage stage;
    // Texture for filled star rating icon. Texture for empty star rating icon
    private Texture fullStar, emptyStar;
    // SpriteBatch for rendering graphics
    private SpriteBatch batch;
    // Player's achieved star rating (0-3)
    private int starRating;
    // Current level number
    private int level;
    // Background texture for the completion screen
    private Texture backgroundTexture;
    // Player's completion time as formatted string
    private String time;
    // Sound effect for button interactions
    private Sound Button;


    /**
     * Constructs a new tutorial completion screen.
     * Initializes UI components and loads required assets.
     *
     * @param game The main game instance
     * @param starRating Number of stars achieved (0-3)
     * @param time Formatted string of completion time
     */
    public TutorialCompleted(MazeRunnerGame game, int starRating, String time) {
        this.game = game;
        this.starRating = starRating;
        this.batch = game.getSpriteBatch();
        this.time = time;
        stage = new Stage(new ScreenViewport(), batch);
        backgroundTexture = new Texture(Gdx.files.internal("levelsbackground.png"));
        fullStar = new Texture(Gdx.files.internal("full_star.png"));
        emptyStar = new Texture(Gdx.files.internal("empty_star.png"));
        backgroundTexture = new Texture(Gdx.files.internal("levelsbackground.png"));
        Button = Gdx.audio.newSound(Gdx.files.internal("button.mp3"));
        setupUI();
    }

    /**
     * Sets up the UI layout including star rating display,
     * completion time, and navigation buttons.
     * Creates and positions all UI elements in a table layout.
     */
    private void setupUI() {
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        // Add "You Won!" text
        Label titleLabel = new Label("Tutorial Completed!", game.getSkin(), "title"); // "title" style must exist in your skin
        table.add(titleLabel).padBottom(50).row();
        table.add(new Label(time, game.getSkin(), "default")).padBottom(20).row();
        Table starsTable = new Table();
        for (int i = 0; i < 3; i++) {
            if (i < starRating) {
                starsTable.add(new Image(fullStar)).pad(15).size(128, 128); // Set size and padding
            } else {
                starsTable.add(new Image(emptyStar)).pad(15).size(128, 128);
            }
        }
        table.add(starsTable).padBottom(20).row();

        TextButton playAgainButton = new TextButton("Go to Game!", game.getSkin());
        TextButton exitButton = new TextButton("Exit to Main Menu", game.getSkin());

        playAgainButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                Button.play(game.getSFXsound());
                game.setScreen(new LoadingScreen(game,"Level-1.tmx", 0 ,false));
            }
        });

        exitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                Button.play(game.getSFXsound());
                game.StopGameMusic();
                Music backgroundMusic = game.getBackgroundMusic();
                if (backgroundMusic != null) {
                    backgroundMusic.setLooping(true);
                    backgroundMusic.setVolume(game.getVolume());
                    backgroundMusic.play();
                }
                game.goToMenu();
            }
        });

        table.add(playAgainButton).pad(10).row();
        table.add(exitButton).pad(10);
    }

    /**
     * Renders the completion screen.
     * Draws the background and updates all UI elements.
     *
     * @param delta Time in seconds since last render
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        batch.draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.end();

        stage.act(delta);
        stage.draw();
    }

    /**
     * Handles screen resize events.
     * Updates the viewport and UI layout.
     *
     * @param width New screen width
     * @param height New screen height
     */
    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    /**
     * Called when this screen becomes the current screen.
     * Sets up input processing for UI interactions.
     */
    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    /**
     * Called when this screen is no longer the current screen.
     * Cleans up input processing.
     */
    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    /**
     * Called when the game is paused.
     * Currently not implemented.
     */
    @Override
    public void pause() {}

    /**
     * Called when the game resumes from a paused state.
     * Currently not implemented.
     */
    @Override
    public void resume() {}

    /**
     * Disposes of resources to prevent memory leaks.
     * Cleans up the stage and textures.
     */
    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
    }
}
