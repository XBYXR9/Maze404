package de.tum.cit.fop.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;

import java.util.ArrayList;
import java.util.List;

/**
 * The MazeRunnerGame class represents the core of the Maze Runner game.
 * <p>
 * It manages the screens and global resources like SpriteBatch and Skin.
 * </p>
 */
public class MazeRunnerGame extends Game {
    // Screens used in the game.
    private MenuScreen menuScreen;
    private GameScreen gameScreen;
    //Sound effects volume.
    private float SFXsound = 0.5f;
    // Sprite Batch for rendering
    private SpriteBatch spriteBatch;

    // UI Skin
    private Skin skin;

    // Character animation downwards
    private Animation<TextureRegion> characterDownAnimation;

    // Background music and audio settings
    private Music backgroundMusic;
    private Music gameplayMusic;
    //Volume level (0.0 to 1.0)
    // Default volume level (50%)
    private float volume = 0.5f;
    //Flag to indicate if music is muted.
    private boolean musicMuted = false;

    // Level management. List of level files.
    private List<String> levels;
    private int currentLevelIndex = 0;

    /**
     * Constructor for MazeRunnerGame.
     *
     * @param fileChooser The file chooser for the game, typically used in desktop environment.
     */
    public MazeRunnerGame(NativeFileChooser fileChooser) {
        super();
    }

    /**
     * Called when the game is created.
     * Initializes the SpriteBatch and Skin.
     */
    @Override
    public void create() {
        // Create SpriteBatch
        spriteBatch = new SpriteBatch();
        // Load UI skin
        loadSkin();
        // Load level files
        loadLevels();
        // Load character animation
        this.loadCharacterAnimation();

        // Initialize and play background music
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("background.mp3"));
        gameplayMusic = Gdx.audio.newMusic(Gdx.files.internal("game.mp3"));
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(volume);
        backgroundMusic.play();
        // Navigate to the menu screen
        setScreen(new Comic(this));
    }

    /**
     * Renders the game screen.
     * <p>
     * Includes handling for fullscreen toggle using F6.
     * </p>
     */
    public void render() {
        super.render();
        if (Gdx.input.isKeyJustPressed(Input.Keys.F6)) {
            if (Gdx.graphics.isFullscreen()) {
                Graphics.DisplayMode displayMode = Gdx.graphics.getDisplayMode();
                Gdx.graphics.setWindowedMode(
                        Math.round(0.8f * displayMode.width),
                        Math.round(0.8f * displayMode.height)
                );
            } else {
                Graphics.DisplayMode displayMode = Gdx.graphics.getDisplayMode();
                Gdx.graphics.setFullscreenMode(displayMode);
            }
        }
    }

    /**
     * Retrieves the background music.
     *
     * @return The background {@link Music} instance.
     */
    public Music getBackgroundMusic() {
        return backgroundMusic;
    }

    /**
     * Loads the available level files into a list.
     */

    private void loadLevels() {
        levels = new ArrayList<>();
        levels.add("maps/level-1.properties");
        levels.add("maps/level-2.properties");
        levels.add("maps/level-3.properties");
        levels.add("maps/level-4.properties");
        levels.add("maps/level-5.properties");
    }

    /**
     * Retrieves the sound effects volume.
     *
     * @return The sound effects volume.
     */
    public float getSFXsound() {
        return SFXsound;
    }

    /**
     * Switches to the menu screen.
     */
    public void goToMenu() {
        this.setScreen(new MenuScreen(this)); // Set the current screen to MenuScreen
        if (gameScreen != null) {
            gameScreen.dispose(); // Dispose the game screen if it exists
            gameScreen = null;
        }
    }

    /**
     * Starts the game from the first level.
     */

    /**
     * Switches to the next level.
     */
    public void nextLevel() {
        if (currentLevelIndex < levels.size() - 1) {
            currentLevelIndex++;
            goToGame(levels.get(currentLevelIndex), currentLevelIndex);
        } else {
            goToMenu(); // Return to menu if no more levels
        }
    }

    /**
     * Switches to the game screen for a specific level file.
     *
     * @param levelFile The level file to load.
     * @param level     The index of the level.
     */
    public void goToGame(String levelFile, int level) {
        gameScreen = new GameScreen(this, levelFile);
        gameScreen.setCurrentLevel(level);
        setScreen(gameScreen);
        gameScreen.show();
        gameScreen.GoToNewLevelMod();
        gameScreen.loadLevel(levelFile);
        startGame();
        if (menuScreen != null) {
            menuScreen.dispose(); // Dispose the menu screen if it exists
            menuScreen = null;
        }
    }

    /**
     * Loads the character animation from the character.png file.
     */
    private void loadCharacterAnimation() {
        Texture walkSheet = new Texture(Gdx.files.internal("character.png"));

        int frameWidth = 16;
        int frameHeight = 32;
        int animationFrames = 4;

        // libGDX internal Array instead of ArrayList because of performance
        Array<TextureRegion> walkFrames = new Array<>(TextureRegion.class);

        // Add all frames to the animation
        for (int col = 0; col < animationFrames; col++) {
            walkFrames.add(new TextureRegion(walkSheet, col * frameWidth, 0, frameWidth, frameHeight));
        }

        characterDownAnimation = new Animation<>(0.1f, walkFrames);
    }

    /**
     * Sets the volume for the background music.
     *
     * @param volume The volume level (0.0 to 1.0).
     */
    public void setVolume(float volume) {
        this.volume = volume;
        if (!musicMuted && backgroundMusic != null) {
            backgroundMusic.setVolume(volume);
        }
    }

    /**
     * Sets the sound effects volume.
     *
     * @param volume The sound effects volume (0.0 to 1.0).
     */
    public void setSFX(float volume) {
        SFXsound = volume;
    }


    /**
     * Toggles music muting.
     *
     * @param muted {@code true} to mute the music; {@code false} to unmute.
     */
    public void setMusicMuted(boolean muted) {
        this.musicMuted = muted;
        if (backgroundMusic != null) {
            backgroundMusic.setVolume(muted ? 0 : volume);
        }
    }

    /**
     * Toggles game music muting.
     *
     * @param muted {@code true} to mute the game music; {@code false} to unmute.
     */
    public void setGameMusicMuted(boolean muted) {
        this.musicMuted = muted;
        if (gameplayMusic != null) {
            gameplayMusic.setVolume(muted ? 0 : volume);
        }
    }

    /**
     * Starts the game by switching music tracks.
     */
    public void startGame() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
        }
        if (gameplayMusic != null) {
            gameplayMusic.setLooping(true);
            gameplayMusic.setVolume(volume);
            gameplayMusic.play();
        }
    }

    /**
     * Stops the game music.
     */
    public void StopGameMusic() {
        if (gameplayMusic != null) {
            gameplayMusic.stop();
        }
    }

    /**
     * Sets the game volume.
     *
     * @param volume The volume level (0.0 to 1.0).
     */
    public void setGameVolume(float volume) {
        this.volume = volume;
        if (!musicMuted && gameplayMusic != null) {
            gameplayMusic.setVolume(volume);
        }
    }


    /**
     * Cleans up resources when the game is disposed.
     */
    @Override
    public void dispose() {
        // Hide the current screen
        getScreen().hide();
        // Dispose the current screen
        getScreen().dispose();
        // Dispose the spriteBatch
        spriteBatch.dispose();
        // Dispose the skin
        skin.dispose();
        if (backgroundMusic != null) {
            // Dispose the music
            backgroundMusic.dispose();
        }
    }


    /**
     * Getter Method
     * Retrieves the UI skin.
     *
     * @return The {@link Skin} instance.
     */
    public Skin getSkin() {
        return skin;
    }

    /**
     * Loads the UI skin from the JSON file.
     */
    private void loadSkin() {
        skin = new Skin(Gdx.files.internal("craft/craftacular-ui.json"));
        skin.addRegions(new TextureAtlas(Gdx.files.internal("craft/craftacular-ui.atlas")));
    }

    /**
     * Retrieves the character's downward animation.
     *
     * @return The downward {@link Animation} instance.
     */
    public Animation<TextureRegion> getCharacterDownAnimation() {
        return characterDownAnimation;
    }

    /**
     * Retrieves the SpriteBatch used for rendering.
     *
     * @return The {@link SpriteBatch} instance.
     */
    public SpriteBatch getSpriteBatch() {
        return spriteBatch;
    }

    /**
     * Checks if the music is muted.
     * New methods - for Settings
     *
     * @return {@code true} if music is muted; {@code false} otherwise.
     */
    public boolean isMusicMuted() {
        return musicMuted;
    }

    /**
     * Retrieves the current volume level.
     *
     * @return The volume level (0.0 to 1.0).
     */
    public float getVolume() {
        return volume;
    }
}
