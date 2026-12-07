package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * Represents the comic screen in the maze game that displays story content.
 * This screen shows a background image and provides a continue button to proceed to the menu.
 * Extends ScreenAdapter to integrate with the libGDX screen management system.
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class Comic extends com.badlogic.gdx.ScreenAdapter {
    private final MazeRunnerGame game;
    private final SpriteBatch spriteBatch;
    private final Stage stage;
    private Texture backgroundTexture;
    private TextButton skipButton;
    private Sound buttonSound;
    private TextButton skipNowButton; // Skip button (Always visible until animation ends)
    private TextButton replayButton;  // Replay button (Visible after animation ends)

    // Animation Variables
    private Animation<TextureRegion> comicAnimation;
    private float stateTime;
    private Texture[] frameTextures;
    private static final int FRAME_COUNT = 1275; // Total frames
    private static final float TARGET_DURATION = 50f; // Duration in seconds -80+ is slower frame speed
    private boolean animationFinished = false; // Track animation completion

    /**
     * Constructs a new Comic screen instance.
     * Initializes the basic components needed for rendering the comic screen.
     *
     * @param game The main game instance that manages this screen
     */
    public Comic(MazeRunnerGame game) {
        this.game = game;
        this.spriteBatch = game.getSpriteBatch();
        this.stage = new Stage(new ScreenViewport(), spriteBatch);
        this.buttonSound = Gdx.audio.newSound(Gdx.files.internal("button.mp3"));

        loadAnimation();
    }

    /**
     * Called when this screen becomes the current screen.
     * Initializes the background texture, sets up the skip and the continue button,
     * and configures input processing.
     */

    @Override
    public void show() {
        backgroundTexture = new Texture(Gdx.files.internal("comicbackground2.png"));

        // Continue Button (Shown after animation ends)
        skipButton = new TextButton("Continue", game.getSkin());
        skipButton.setVisible(false);
        skipButton.addListener(new ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                buttonSound.play(game.getSFXsound());
                game.goToMenu();
            }
        });

        // Replay Story Button (Visible only after animation ends)
        replayButton = new TextButton("Replay Story", game.getSkin());
        replayButton.setVisible(false);
        replayButton.addListener(new ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                buttonSound.play(game.getSFXsound());
                stateTime = 0f;  // Restart animation
                animationFinished = false;

                // Hide Replay & Continue, Show Skip
                replayButton.setVisible(false);
                skipButton.setVisible(false);
                skipNowButton.setVisible(true);
            }
        });

// Add to the stage
        stage.addActor(replayButton);


        // Skip Button (Visible until animation ends)
        skipNowButton = new TextButton("Skip", game.getSkin());
        skipNowButton.setVisible(true); // Initially visible
        skipNowButton.addListener(new ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                buttonSound.play(game.getSFXsound());

                // Jump to the last frame instantly
                stateTime = comicAnimation.getAnimationDuration();

                // Hide Skip button, Show Continue button
                skipNowButton.setVisible(false);
                skipButton.setVisible(true);
            }
        });

        stage.addActor(skipButton);
        stage.addActor(skipNowButton);

        Gdx.input.setInputProcessor(stage);
        updateButtonPosition(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }


    /**
     * Loads animation frames and creates an animation sequence.
     */
    private void loadAnimation() {
        frameTextures = new Texture[FRAME_COUNT];
        TextureRegion[] regions = new TextureRegion[FRAME_COUNT];

        float frameDuration = TARGET_DURATION / FRAME_COUNT;


        for (int i = 0; i < FRAME_COUNT; i++) {
            try {
                String framePath = String.format("frames_comics/frame_%04d.png", i + 1);
                frameTextures[i] = new Texture(Gdx.files.internal(framePath));
                frameTextures[i].setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                regions[i] = new TextureRegion(frameTextures[i]);
            } catch (Exception e) {
                Gdx.app.error("ComicScreen", "Failed to load frame: " + i, e);
                Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
                frameTextures[i] = new Texture(pixmap);
                pixmap.dispose();
                regions[i] = new TextureRegion(frameTextures[i]);
            }
        }

        comicAnimation = new Animation<>(frameDuration, regions);
        stateTime = 0f;
    }

    /**
     * Renders the comic screen.
     * Draws the background texture and updates the stage for UI elements.
     *
     * @param delta The time in seconds since the last render
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stateTime += delta;

        TextureRegion currentFrame = comicAnimation.getKeyFrame(stateTime, false);
        if (comicAnimation.isAnimationFinished(stateTime)) {
            animationFinished = true;
            skipButton.setVisible(true);  // Show "Continue" button
            skipNowButton.setVisible(false); // Hide "Skip" button
            replayButton.setVisible(true); // Show "Replay Story" button
        }



        spriteBatch.begin();
        // Draw background
        spriteBatch.draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        // Draw animation in center (40% of screen)
        if (!animationFinished) {
            float screenWidth = Gdx.graphics.getWidth();
            float screenHeight = Gdx.graphics.getHeight();
            float frameWidth = screenWidth * 0.4f;
            float frameHeight = frameWidth * ((float) currentFrame.getRegionHeight() / currentFrame.getRegionWidth());
            float x = (screenWidth - frameWidth) / 2;
            float y = (screenHeight - frameHeight) / 2;

            spriteBatch.draw(currentFrame, x, y, frameWidth, frameHeight);
        }

        spriteBatch.end();

        // Draw stage for UI elements
        stage.act(delta);
        stage.draw();
    }


    /**
     * Handles screen resize events.
     * Updates the viewport and repositions UI elements.
     *
     * @param width The new screen width
     * @param height The new screen height
     */
    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        updateButtonPosition(width, height);
    }

    /**
     * Updates the position of the Skip button based on screen size.
     * Positions the button in the bottom-right corner with a margin.
     *
     * @param width The current screen width
     * @param height The current screen height
     */
    private void updateButtonPosition(int width, int height) {
        skipButton.setPosition(width - skipButton.getWidth() - 20, 20); // Bottom-right
        skipNowButton.setPosition(width - skipNowButton.getWidth() - 20, 80); // Above Continue
        replayButton.setPosition(20, 20); // Bottom-left
    }



    /**
     * Called when this screen is no longer the current screen.
     * Disposes of resources to prevent memory leaks.
     */
    @Override
    public void hide() {
        stage.dispose();
        backgroundTexture.dispose();
        disposeFrames();
    }

    /**
     * Disposes of the loaded animation frames to free memory.
     */
    private void disposeFrames() {
        if (frameTextures != null) {
            for (Texture texture : frameTextures) {
                if (texture != null) {
                    texture.dispose();
                }
            }
        }
    }
}
