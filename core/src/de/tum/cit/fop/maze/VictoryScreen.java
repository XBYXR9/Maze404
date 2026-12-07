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
 * A screen class that displays the victory screen when a player completes the game.
 * This screen shows the player's performance with a star rating system and completion time,
 * and provides options to play again or return to the main menu.
 *
 * @author Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class VictoryScreen implements Screen {
    private MazeRunnerGame game;
    private Stage stage;
    private Texture fullStar, emptyStar;
    private SpriteBatch batch;
    private int starRating;
    private int level;
    private Texture backgroundTexture;
    private String time;
    private Sound Button;


    /**
     * Constructs a new VictoryScreen with the given game instance, star rating, and completion time.
     *
     * @param game The main game instance
     * @param starRating The number of stars earned (0-3)
     * @param time The completion time as a formatted string
     */
    public VictoryScreen(MazeRunnerGame game, int starRating, String time) {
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
     * Sets up the user interface elements of the victory screen including
     * the title, star rating display, and navigation buttons.
     */
    private void setupUI() {
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        // Add "You Won!" text
        Label titleLabel = new Label("You Won!", game.getSkin(), "title"); // "title" style must exist in your skin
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

        TextButton playAgainButton = new TextButton("Play Again", game.getSkin());
        TextButton exitButton = new TextButton("Exit to Main Menu", game.getSkin());

        playAgainButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                Button.play(game.getSFXsound());
                game.goToGame("level-1.tmx", 0); // Restart from Level 1
            }
        });

        exitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                Button.play(game.getSFXsound());
                game.goToMenu();
            }
        });

        table.add(playAgainButton).pad(10).row();
        table.add(exitButton).pad(10);
    }

    /**
     * Renders the victory screen, including the background and all UI elements.
     *
     * @param delta The time in seconds between the last and current frame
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
     * Called when the screen is resized.
     *
     * @param width The new width of the screen
     * @param height The new height of the screen
     */
    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }


    /**
     * Called when this screen becomes the current screen.
     * Sets up the input processor for the stage.
     */
    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }


    /**
     * Called when this screen is no longer the current screen.
     * Removes the input processor.
     */
    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }


    /**
     * Called when the game is paused.
     */
    @Override
    public void pause() {}

    /**
     * Called when the game is resumed.
     */
    @Override
    public void resume() {}

    /**
     * Disposes of resources used by this screen.
     * This method should be called when the screen is no longer needed.
     */
    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
    }
}
