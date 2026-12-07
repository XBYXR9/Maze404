package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Timer;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.audio.Sound;

import java.util.Random;

/**
 * Represents the game screen where the maze runner game is displayed.
 * This class manages rendering, updating, and handling user input.
 * The GameScreen class handles the main gameplay, including rendering the map,
 * managing game objects like ghosts, skeletons, keys, hearts, shields, and handling
 * player interactions such as movement, collisions, and level transitions.
 * <p>
 * It also manages the pause menu, settings, and visual effects like blurring.
 * </p>
 *
 * @author Yahya, Kirlin, Eyas
 * @version -
 * @since 2024-12-12
 */

public class GameScreen implements Screen {
    //Reference to the main game class.
    private MazeRunnerGame game;
    //Camera for rendering the game world.
    private OrthographicCamera camera;
    //Animation for character moving in different directions.
    private Animation<TextureRegion> characterDownAnimation, characterUpAnimation, characterLeftAnimation, characterRightAnimation;
    //Tracks the state time for animations.
    private float stateTime;
    //Character's X position. Character's Y position.
    private float characterX = 1, characterY = 1;
    //Current direction the character is facing.
    private String currentDirection = "up";
    //Movement speed in pixels per second.
    private float MOVE_SPEED = 65f;
    //Flag indicating if the character is moving.
    private boolean isMoving = true;
    //Map dimensions in pixels.
    float mapX, mapY;
    //Array of collision walls.
    private Array<Rectangle> collisionWalls = new Array<>();
    //List of Ghost enemies.
    private Array<Ghost> ghosts;
    //Texture for Ghost sprites.
    private Texture ghostTexture;
    //List of Skeleton enemies.
    private Array<Skeleton> Skeletons;
    //Texture for Skeleton sprites.
    private Texture skeletonTexture;
    //Texture for Key objects.
    private Texture keyTexture;
    //Texture for Door objects.
    private Texture doorTexture;
    //List of Key objects in the level.
    private Array<Key> keys;
    //Texture for SpikeTrap objects.
    private Texture SpikesTexture;
    //The Door object in the level.
    private Door door;
    //Count of collected keys.
    private int collectedKeysCount = 0;
    //Number of keys required to open the door.
    private final int requiredKeys = 3;
    //Lists of enemies and objects per level.
    private Array<Array<Ghost>> levelGhosts = new Array<>();
    private Array<Array<Key>> levelKeys = new Array<>();
    private Array<Door> levelDoors = new Array<>();
    private Array<Array<Skeleton>> levelSkeletons = new Array<>();
    //Animation for the door.
    private Animation<TextureRegion> doorAnimation;
    //Current level index.
    private int currentLevel = 0;
    //Target X positions per level.
    private float[] AtargetX = {212, 292, 356, 228, 1};
    //Target Y positions per level.
    private float[] AtargetY = {1, 1, 1, 1, 305};
    //Current target X position based on level. Current target Y position based on level.
    private float targetX = AtargetX[currentLevel], targetY = AtargetY[currentLevel];
    //Door coordinates per level.
    private float[] DoorCoordinatesX = {184.0f, 280.0f, 360.0f, 936.0f, 1304.0f};
    private float[] DoorCoordinatesY = {376.0f, 532.0f, 692.0f, 360.0f, 616.0f};
    //List of Heart objects.
    private Array<Heart> hearts;
    //Texture for Heart objects.
    private Texture heartTexture;
    //List of Shield objects.
    private Array<Shield> shields;
    // Texture for Shield objects
    private Texture shieldTexture;
    //Texture for Hextech objects.
    private Texture HextechTexture;
    //Level names for display.
    private String[] levelnames = {
            "Level 1: Where am I?!",
            "Level 2: How do I get out?",
            "Level 3: Am I in a loop?",
            "Level 4: Ok this place is nice!",
            "Level 5: Is this the END?!"};

    private int[] StarRatingTime = {40, 90, 150, 220, 340};
    //List of Hextech objects.
    private Array<Hextech> hextechs;
    //Flag indicating if boundaries are demolished.
    private boolean isBoundriesOff = false;
    //Flag indicating if the character has been hit.
    private boolean isHit = false;
    //Timer for hit flash effect.
    private float hitTimer = 0f;
    //Duration of the hit flash effect.
    private final float HIT_FLASH_DURATION = 0.5f;
    //Position of the door.
    private Vector2 doorPosition;

    //Sounds for various in-game actions.
    private Sound itemCollectSound;
    private Sound levelCompleteSound;
    private Sound rightStepSound;
    private Sound leftStepSound;
    private Sound hitSound;
    private Sound heartbeatSound;
    private Sound deathSound;
    private Sound Button;
    private boolean hextechCollected = false;

    //Heartbeat loop ID for managing looping sounds.
    private long heartbeatLoopId = -1;
    //Timer for step sound interval.
    private float stepTimer = 0f;
    //Normal interval between step sounds
    private final float NORMAL_STEP_INTERVAL = 0.3f;
    //Fast interval between step sounds when sprinting.
    private final float FAST_STEP_INTERVAL = 0.15f;
    //Current step interval.
    private float stepInterval = NORMAL_STEP_INTERVAL;
    //Flag to toggle between right and left step sounds.
    private boolean playRightStep = true;
    //Timer for red overlay effect when low health.
    private float redOverlayTimer = 0f;
    //Speed of the red overlay flashing.
    private final float RED_OVERLAY_SPEED = 1f;
    //List of SpikeTrap objects.
    private Array<SpikeTrap> spikeTraps;
    // List of Shimmer objects
    private Array<Shimmer> shimmers;
    // Texture for Shimmer objects
    private Texture shimmerTexture;
    // Timer to track speed boost duration
    private boolean speedBoostActive = false;
    private float speedBoostTimer = 0f;
    private final float SPEED_BOOST_DURATION = 10f;



    /**
     * Positions of Hextech objects per level.
     */
    private final Array<Vector2[]> HextechPositionsByLevel = new Array<>(new Vector2[][]{
            // Level 1
            {},
            // Level 2
            {},
            // Level 3
            {},
            // Level 4
            {},
            // Level 5
            {new Vector2(407, 39), new Vector2(807, 615), new Vector2(39, 39), new Vector2(1399, 39)}
    });
    /**
     * Positions of Shimmer objects per level.
     */
    private final Array<Vector2[]> shimmerPositionsByLevel = new Array<>(new Vector2[][]{ //6 8
            // Level 1
                {new Vector2(358, 248)},
            // Level 2
            {new Vector2(254, 32), new Vector2(422, 424)},
            // Level 3
            {new Vector2(326, 40),new Vector2(326, 488), new Vector2(534, 632)},
            // Level 4
            {new Vector2(294, 72), new Vector2(70, 24) ,new Vector2(262, 344), new Vector2(214, 520)},
            // Level 5
            {new Vector2(22, 232) ,new Vector2(902, 504), new Vector2(70, 488),new Vector2(414, 326), new Vector2(1110, 440)}
    });


    /**
     * Positions of Shield objects per level.
     */
    private final Array<Vector2[]> shieldPositionsByLevel = new Array<>(new Vector2[][]{
            // Level 1
            {new Vector2(318, 304)},
            //level 2
            {new Vector2(358, 40), new Vector2(318, 456)},
            // Level 3
            {new Vector2(118, 310), new Vector2(502, 24), new Vector2(614, 266)},
            // Level 4
            {new Vector2(22, 327), new Vector2(342, 360), new Vector2(454, 23), new Vector2(614, 167)},
            // Level 5
            {new Vector2(686, 80), new Vector2(422, 152), new Vector2(214, 423), new Vector2(1262, 454), new Vector2(86, 104)}
    });

    /**
     * Positions of Ghost objects per level.
     */
    private final Array<Vector2[]> ghostPositionsByLevel = new Array<>(new Vector2[][]{
            //level 1
            {new Vector2(100, 115)},
            // level 2
            {new Vector2(51, 152), new Vector2(187, 510)},
            //level 3
            {new Vector2(35, 420), new Vector2(595, 264), new Vector2(531, 612)},
            // level 4
            {new Vector2(371, 130), new Vector2(435, 524), new Vector2(788, 456), new Vector2(51, 534)},
            // level 5
            {new Vector2(643, 134), new Vector2(371, 180), new Vector2(467, 614), new Vector2(515, 450), new Vector2(131, 198)} //

    });

    /**
     * Positions of Skeleton objects per level.
     */
    private final Array<Vector2[]> skeletonPositionsByLevel = new Array<>(new Vector2[][]{
            // level 1
            {new Vector2(50, 294)},
            // level 2
            {new Vector2(452, 516), new Vector2(211, 276)},
            // level 3
            {new Vector2(403, 676), new Vector2(499, 266), new Vector2(99, 100)},
            // level 4
            {new Vector2(627, 164), new Vector2(851, 150), new Vector2(659, 518), new Vector2(323, 358)},
            // level 5
            {new Vector2(171, 558), new Vector2(1235, 560), new Vector2(1091, 334), new Vector2(1379, 422), new Vector2(1347, 54)}
    });

    /**
     * Positions of Key objects per level.
     */
    private final Array<Vector2[]> KeyPositionsByLevel = new Array<>(new Vector2[][]{
            // level 1
            {new Vector2(37, 294), new Vector2(84, 230), new Vector2(372, 85)},
            // level 2
            {new Vector2(52, 168), new Vector2(436, 520), new Vector2(196, 280)},
            // level 3
            {new Vector2(500, 280), new Vector2(516, 488), new Vector2(37, 404)},
            // level 4
            {new Vector2(452, 526), new Vector2(372, 120), new Vector2(868, 152)},
            // level 5
            {new Vector2(452, 615), new Vector2(1380, 436), new Vector2(628, 135)},
    });

    /**
     * Positions of Heart objects per level.
     */
    private final Array<Vector2[]> heartPositionsByLevel = new Array<>(new Vector2[][]{
            // level 1
            {new Vector2(172, 240), new Vector2(244, 53)},
            // level 2
            {new Vector2(84, 406), new Vector2(244, 390)},
            // level 3
            {new Vector2(20, 325), new Vector2(68, 468), new Vector2(85, 100)},
            // level 4
            {new Vector2(52, 520), new Vector2(676, 88), new Vector2(564, 518), new Vector2(516, 294)},
            // level 5
            {new Vector2(196, 132), new Vector2(1028, 85), new Vector2(692, 518), new Vector2(564, 614)}
    });

    /**
     * Positions of SpikeTrap objects per level.
     */
    private final Array<Vector2[]> spikeTrapPositionsByLevel = new Array<>(new Vector2[][]{
            // level 1
            {new Vector2(96, 290), new Vector2(80, 242), new Vector2(352, 82)},
            // level 2
            {new Vector2(16, 50), new Vector2(480, 514), new Vector2(240, 274)},
            // level 3
            {new Vector2(480, 226), new Vector2(528, 466), new Vector2(32, 434)},
            // Level 4
            {new Vector2(400, 530), new Vector2(368, 98), new Vector2(896, 162)},
            // Level 5
            {new Vector2(416, 610), new Vector2(640, 162), new Vector2(1344, 466)}
    });

    /**
     * Initializes game objects for the current level.
     */
    private void initializeLevelObjects() {
        if (ghostTexture != null && skeletonTexture != null && keyTexture != null && heartTexture != null && shieldTexture != null && HextechTexture != null && SpikesTexture != null && shimmerTexture != null) {
            ghosts.clear();
            Skeletons.clear();
            keys.clear();
            hearts.clear();
            shields.clear();
            hextechs.clear();
            spikeTraps.clear();
            shimmers.clear();

            // Initialize ghosts
            Vector2[] currentGhostPositions = ghostPositionsByLevel.get(currentLevel);
            for (Vector2 pos : currentGhostPositions) {
                ghosts.add(new Ghost(pos.x, pos.y, "mobghost.png", 16, 16));
            }
            // Initialize keys
            Vector2[] currentKeyPositions = KeyPositionsByLevel.get(currentLevel);
            for (Vector2 pos : currentKeyPositions) {
                keys.add(new Key(pos, "key.png", 8, 8)); // Add keys to the array
            }
            // Initialize hearts
            Vector2[] currentHeartPositions = heartPositionsByLevel.get(currentLevel);
            for (Vector2 pos : currentHeartPositions) {
                hearts.add(new Heart(pos, "floatingheart.png", 16, 16)); // 16x16 heart frames
            }
            // Initialize skeletons
            Vector2[] currentSkeletonPositions = skeletonPositionsByLevel.get(currentLevel);
            for (Vector2 pos : currentSkeletonPositions) {
                Skeletons.add(new Skeleton(pos.x, pos.y, "mobskeleton.png", 16, 16, map));
            }

            // Add shields
            Vector2[] currentShieldPositions = shieldPositionsByLevel.get(currentLevel);
            for (Vector2 pos : currentShieldPositions) {
                shields.add(new Shield(new Vector2(pos.x, pos.y), "shield.png"));
            }
            // Add Hextech if applicable
            if (currentLevel >= 4) {
                Vector2[] currentHexTechPositions = HextechPositionsByLevel.get(currentLevel);
                Random rnd = new Random();
                Vector2 posHex = new Vector2(currentHexTechPositions[rnd.nextInt(0, currentHexTechPositions.length)]);
                hextechs.add(new Hextech(new Vector2(posHex.x, posHex.y), "hextech.png"));
            }
            // Add shimmers
            Vector2[] currentShimmerPositions = shimmerPositionsByLevel.get(currentLevel);
            for (Vector2 pos : currentShimmerPositions) {
                shimmers.add(new Shimmer(pos, "shimmer.png", 16, 16));
            }

            // Initialize SpikeTraps
            Vector2[] currentSpikeTrapPositions = spikeTrapPositionsByLevel.get(currentLevel);
            for (Vector2 pos : currentSpikeTrapPositions) {
                spikeTraps.add(new SpikeTrap(pos, "spiketrap.png"));
            }
        }
    }

    /**
     * Sets the current level index.
     *
     * @param currentLevel The current level index to set.
     */
    public void setCurrentLevel(int currentLevel) {
        this.currentLevel = currentLevel;
    }

    //Tiled map and its renderer.
    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;

    /**
     * Level management.
     * Array of level files
     */
    private final String[] levels = {
            "level-1.tmx",
            "level-2.tmx",
            "level-3.tmx",
            "level-4.tmx",
            "level-5.tmx"};

    private boolean paused = false;
    private Stage pauseStage;
    private boolean settingsMode = false;
    private SettingsScreen settingsScreen;

    private FrameBuffer frameBuffer;
    private ShaderProgram blurShader;

    private HUD hud;


    /**
     * Initializes the game screen.
     *
     * @param game      Reference to the main game class.
     * @param levelFile The level file to load.
     */
    public GameScreen(MazeRunnerGame game, String levelFile) {
        // Constructor logic
        this.game = game;
        this.keys = new Array<>();
        this.hearts = new Array<>();
        this.shields = new Array<>();
        this.hextechs = new Array<>();
        this.shimmers = new Array<>();
        // Initialize the SettingsScreen
        this.settingsScreen = new SettingsScreen(game);
        loadLevel(levels[currentLevel]);
        hud = new HUD(game.getSpriteBatch(), new Vector2(characterX, characterY), new Vector2(DoorCoordinatesX[currentLevel], DoorCoordinatesY[currentLevel]));
        setupPauseMenu();
        setupBlurEffect();
        GoToNewLevelMod();
    }

    /**
     * Handles character hit event.
     * Reduces health and plays hit sound.
     */
    private void onCharacterHit() {
        isHit = true;
        hitTimer = HIT_FLASH_DURATION;
        hud.reduceHealth(0.5f);
        hitSound.play(game.getSFXsound());
    }

    /**
     * Handles maximum character hit event.
     * Reduces health by maximum and plays hit sound.
     */
    private void onCharacterHitMax() {
        isHit = true;
        hitTimer = HIT_FLASH_DURATION;
        hud.reduceHealth(1.0f);
        hitSound.play(game.getSFXsound());
    }

    /**
     * Checks if a tile at the specified coordinates is blocked.
     *
     * @param x The X-coordinate to check.
     * @param y The Y-coordinate to check.
     * @return {@code true} if the tile is blocked; {@code false} otherwise.
     */
    private boolean isTileBlocked(float x, float y) {
        TiledMapTileLayer boundariesLayer = (TiledMapTileLayer) map.getLayers().get("Boundaries");
        float hitboxWidth = 8;
        float hitboxHeight = 8;
        int mapWidthInTiles = map.getProperties().get("width", Integer.class);
        int mapHeightInTiles = map.getProperties().get("height", Integer.class);
        float tileWidth = boundariesLayer.getTileWidth();
        float tileHeight = boundariesLayer.getTileHeight();
        float mapWidthInWorld = mapWidthInTiles * tileWidth;
        float mapHeightInWorld = mapHeightInTiles * tileHeight;

        float[] cornersX = {x, x + hitboxWidth - 1};
        float[] cornersY = {y, y + hitboxHeight - 1};

        if (!door.isOpen()) {
            Rectangle doorBounds = new Rectangle(DoorCoordinatesX[currentLevel] + 8, DoorCoordinatesY[currentLevel] + 8, 16, 16); // Door dimensions
            Rectangle playerBounds = new Rectangle(x, y, hitboxWidth, hitboxHeight);
            if (doorBounds.overlaps(playerBounds)) {
                return true;
            }
        }
        if (x < 0 || y < 0 || (x + hitboxWidth) > mapWidthInWorld || (y + hitboxHeight) > mapHeightInWorld) {
            return true;
        }
        if (isBoundriesOff) {
            return false;
        }
        for (float cornerX : cornersX) {
            for (float cornerY : cornersY) {
                int tileX = (int) (cornerX / boundariesLayer.getTileWidth());
                int tileY = (int) (cornerY / boundariesLayer.getTileHeight());

                if (tileX < 0 || tileY < 0 || tileX >= boundariesLayer.getWidth() || tileY >= boundariesLayer.getHeight()) {
                    return true;
                }

                TiledMapTileLayer.Cell cell = boundariesLayer.getCell(tileX, tileY);
                if (cell != null) {
                    int tileId = cell.getTile().getId();
                    if (tileId >= 1 && tileId <= 8) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * Creates the door animation from the door texture.
     *
     * @return The created door animation.
     */
    private Animation<TextureRegion> createDoorAnimation() {
        TextureRegion[][] tmpFrames = TextureRegion.split(doorTexture, 16, 16);
        TextureRegion[] doorFrames = new TextureRegion[tmpFrames[0].length];
        System.arraycopy(tmpFrames[0], 0, doorFrames, 0, tmpFrames[0].length);
        return new Animation<>(0.1f, doorFrames);
    }

    /**
     * Retrieves the current level index.
     *
     * @return The current level index.
     */
    public int getCurrentLevel() {
        return currentLevel;
    }

    /**
     * Loads the specified level.
     *
     * @param levelFile The level file to load.
     */
    public void loadLevel(String levelFile) {
        if (map != null) {
            map.dispose();
            mapRenderer.dispose();
        }
        map = new TmxMapLoader().load("maps/" + levelFile);
        mapRenderer = new OrthogonalTiledMapRenderer(map);
        calculateMapSize();
        loadCollisions();
    }

    /**
     * Calculates the size of the map in pixels.
     */

    private void calculateMapSize() {
        // Get map properties
        int mapWidthInTiles = map.getProperties().get("width", Integer.class);
        int mapHeightInTiles = map.getProperties().get("height", Integer.class);
        int tileWidth = map.getProperties().get("tilewidth", Integer.class);
        int tileHeight = map.getProperties().get("tileheight", Integer.class);

        // Calculate map size in pixels
        mapX = mapWidthInTiles * tileWidth;
        mapY = mapHeightInTiles * tileHeight;
        Gdx.app.log("MapSize", "Map Size: " + mapX + "x" + mapY);
    }

    /**
     * Loads collision data from the map.
     */
    private void loadCollisions() {
        // Clear any existing walls
        collisionWalls.clear();
        // Get the "Collisions" layer from the Tiled map
        if (map.getLayers().get("Collisions") != null) {
            MapObjects objects = map.getLayers().get("Collisions").getObjects();
            // Add each rectangle in the layer to the collisionWalls array
            for (MapObject object : objects) {
                if (object instanceof RectangleMapObject) {
                    Rectangle rect = ((RectangleMapObject) object).getRectangle();
                    collisionWalls.add(rect);
                    Gdx.app.log("Collision", "Loaded wall at: " + rect);
                }
            }
        } else {
            Gdx.app.log("Collision", "No 'Collisions' layer found!");
        }
    }

    /**
     * Sets up the pause menu stage and its components.
     */
    private void setupPauseMenu() {
        pauseStage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        Table table = new Table();
        table.setFillParent(true);
        pauseStage.addActor(table);

        // Create buttons for pause menu
        TextButton resumeButton = new TextButton("Resume", game.getSkin());
        TextButton retryButton = new TextButton("Retry", game.getSkin());
        TextButton settingsButton = new TextButton("Settings", game.getSkin());
        TextButton exitButton = new TextButton("Exit to main menu", game.getSkin());

        // Add buttons to the table with padding
        table.add(resumeButton).pad(10).row();
        table.add(retryButton).pad(10).row();
        table.add(settingsButton).pad(10).row();
        table.add(exitButton).pad(10);

        // Add listeners for buttons
        resumeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                Button.play(game.getSFXsound());
                paused = false; // Unpause the game
                Gdx.input.setInputProcessor(null); // Reset input processor to default
            }
        });
        retryButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                Button.play(game.getSFXsound());
                paused = false;
                if (heartbeatLoopId != -1) {
                    heartbeatSound.stop();
                    heartbeatLoopId = -1;
                }
                game.goToGame(levels[currentLevel], currentLevel);
                Gdx.input.setInputProcessor(null);
            }
        });
        settingsButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                Button.play(game.getSFXsound());
                settingsMode = true; // Enable settings mode
                Gdx.input.setInputProcessor(settingsScreen.getStage()); // Pass input control to SettingsScreen
            }
        });
        exitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                Button.play(game.getSFXsound());
                game.StopGameMusic();
                if (heartbeatLoopId != -1) {
                    heartbeatSound.stop();
                    heartbeatLoopId = -1;
                }
                // Resume the background music
                Music backgroundMusic = game.getBackgroundMusic(); // Add a getter in MazeRunnerGame for backgroundMusic
                if (backgroundMusic != null) {
                    backgroundMusic.setLooping(true);
                    backgroundMusic.setVolume(game.getVolume());
                    backgroundMusic.play();
                }
                game.goToMenu(); // Navigate back to the main menu
            }
        });
    }

    /**
     * Sets up the blur effect using FrameBuffer and ShaderProgram.
     *
     * @throws RuntimeException if the shader fails.
     */
    private void setupBlurEffect() {
        // FrameBuffer setup
        frameBuffer = new FrameBuffer(Pixmap.Format.RGBA8888, Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), false);

        // Load the blur shader
        ShaderProgram blurShader = new ShaderProgram(
                Gdx.files.internal("shaders/blurVertex.glsl"),
                Gdx.files.internal("shaders/blurFragment.glsl")
        );

        if (!blurShader.isCompiled()) {
            System.err.println("Shader compilation failed: " + blurShader.getLog());
            throw new RuntimeException("Shader compilation failed");
        }
    }

    /**
     * Called when this screen becomes the current screen for a {@link 'Game'}.
     */
    @Override
    public void show() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 600);
        //Expected camera zoom = 0.15f;
        camera.zoom = 0.15f;
        loadCharacterAnimation();
        ghostTexture = new Texture(Gdx.files.internal("mobghost.png"));
        ghosts = new Array<>();
        Skeletons = new Array<>();
        keys = new Array<>();
        spikeTraps = new Array<>();
        keyTexture = new Texture("key.png");
        doorTexture = new Texture("door_animation.png");
        skeletonTexture = new Texture(Gdx.files.internal("mobskeleton.png"));
        heartTexture = new Texture("floatingheart.png");
        shieldTexture = new Texture("shield.png");
        HextechTexture = new Texture("hextech.png");
        SpikesTexture = new Texture("spiketrap.png");
        shimmerTexture = new Texture("shimmer.png");
        itemCollectSound = Gdx.audio.newSound(Gdx.files.internal("item_collect.mp3"));
        levelCompleteSound = Gdx.audio.newSound(Gdx.files.internal("level_complete.mp3"));
        rightStepSound = Gdx.audio.newSound(Gdx.files.internal("right_step.mp3"));
        leftStepSound = Gdx.audio.newSound(Gdx.files.internal("left_step.mp3"));
        hitSound = Gdx.audio.newSound(Gdx.files.internal("hit.mp3"));
        heartbeatSound = Gdx.audio.newSound(Gdx.files.internal("heartbeat.mp3"));
        deathSound = Gdx.audio.newSound(Gdx.files.internal("deathsound.mp3"));
        Button = Gdx.audio.newSound(Gdx.files.internal("button.mp3"));
        hearts = new Array<>();
        Array<TextureRegion> doorFrames = new Array<>();
        for (int i = 0; i < 3; i++) {
            doorFrames.add(new TextureRegion(doorTexture, i * 16, 0, 16, 16));
        }
        doorAnimation = new Animation<>(0.1f, doorFrames);
        door = new Door(new Vector2(DoorCoordinatesX[currentLevel], DoorCoordinatesY[currentLevel]), doorAnimation);
    }

    /**
     * Loads the character animation from the sprite sheet.
     */
    private void loadCharacterAnimation() {
        Texture spriteSheet = new Texture(Gdx.files.internal("character.png"));
        int frameWidth = 16;
        int frameHeight = 32;

        Array<TextureRegion> downFrames = new Array<>();
        Array<TextureRegion> upFrames = new Array<>();
        Array<TextureRegion> leftFrames = new Array<>();
        Array<TextureRegion> rightFrames = new Array<>();

        for (int i = 0; i < 4; i++) {
            downFrames.add(new TextureRegion(spriteSheet, i * frameWidth, 0, frameWidth, frameHeight));
            rightFrames.add(new TextureRegion(spriteSheet, i * frameWidth, frameHeight, frameWidth, frameHeight));
            upFrames.add(new TextureRegion(spriteSheet, i * frameWidth, 2 * frameHeight, frameWidth, frameHeight));
            leftFrames.add(new TextureRegion(spriteSheet, i * frameWidth, 3 * frameHeight, frameWidth, frameHeight));
        }

        characterDownAnimation = new Animation<>(0.1f, downFrames);
        characterUpAnimation = new Animation<>(0.1f, upFrames);
        characterLeftAnimation = new Animation<>(0.1f, leftFrames);
        characterRightAnimation = new Animation<>(0.1f, rightFrames);
        stateTime = 0;
    }

    /**
     * Checks if the player has reached the end door.
     *
     * @param x The player's X position.
     * @param y The player's Y position.
     * @return {@code true} if the door is reached and open; {@code false} otherwise.
     */
    public boolean EndDoor(float x, float y) {
        float hitboxWidth = 3;
        float hitboxHeight = 4;
        float[] cornersX = {x, x + hitboxWidth - 1};
        float[] cornersY = {y, y + hitboxHeight - 1};
        float doorX = DoorCoordinatesX[currentLevel] + 2;
        float doorY = DoorCoordinatesY[currentLevel] + 1;

        if (currentLevel == 3) {
            doorY -= 16;
        }
        float doorWidth = 16;
        float doorHeight = 16;

        if (door.isOpen()) {
            boolean overlapsX = cornersX[1] >= doorX && cornersX[0] <= doorX + doorWidth;
            boolean overlapsY = cornersY[1] >= doorY && cornersY[0] <= doorY + doorHeight;
            return overlapsX && overlapsY;
        }
        return false;
    }

    /**
     * Renders the game screen.
     * <p>
     * This method is responsible for drawing all game elements.
     * </p>
     *
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {
        // Clear the screen
        ScreenUtils.clear(0, 0, 0, 1);
        // Update game volume and music mute status
        game.setGameVolume(game.getVolume());
        game.setGameMusicMuted(game.isMusicMuted());

        if (paused) {
            if (settingsMode) {
                // Render the settings screen if in settings mode
                settingsScreen.render(delta);
                // Skip game rendering when paused
                return;
            }

            // Ensure the camera is positioned above the player
            // Adjust the +50 as needed for offset
            camera.position.set(characterX, characterY + 50, 0);
            camera.update();
            // Render the blurred background
            renderWithBlur();
            // Update the stage
            pauseStage.act(delta);
            // Draw the pause menu
            pauseStage.draw();
            // Skip game rendering when paused
            return;


        }
        if (EndDoor(characterX, characterY)) {
            hud.resetHealth();
            if (heartbeatLoopId != -1) {
                heartbeatSound.stop();
                heartbeatLoopId = -1;
            }
            levelCompleteSound.play(game.getSFXsound());
            float completionTime = hud.getElapsedTime();
            String time = hud.getTimeString();
            int starRating = calculateStarRating(completionTime);
            if (currentLevel == 4) {
                game.setScreen(new VictoryScreen(game, starRating, time));
                currentLevel = 0;
            } else {
                currentLevel++;
                game.setScreen(new LevelCompletionScreen(game, starRating, currentLevel, hud.getTimeString()));
            }

        }
        // Handle camera zoom based on input
        if (camera.zoom <= 0.4f && Gdx.input.isKeyPressed(Input.Keys.E) && !Gdx.input.isKeyPressed(Input.Keys.Q)) {
            camera.zoom *= 1.1f;
        }
        if (camera.zoom >= 0.1f && Gdx.input.isKeyPressed(Input.Keys.Q) && !Gdx.input.isKeyPressed(Input.Keys.E)) {
            camera.zoom *= 0.9f;
        }
        // Handle user input
        handleInput(delta);

        // Handle hit effect
        if (isHit) {
            hitTimer -= Gdx.graphics.getDeltaTime();
            if (hitTimer <= 0) {
                isHit = false;
            }
        }

        // Manage heartbeat sound based on health
        if (hud.getHealth() == 1 && heartbeatLoopId == -1) {
            heartbeatLoopId = heartbeatSound.loop(game.getSFXsound());
        } else if (hud.getHealth() > 1 && heartbeatLoopId != -1) {
            heartbeatSound.stop(heartbeatLoopId);
            heartbeatLoopId = -1;
        }

        // Update animation state time
        if (isMoving) {
            if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
                if(!speedBoostActive){
                    stateTime += delta * 1.2;
                }
                else{
                    stateTime += (delta * 1.2)*1.5;
                }
            } else if(!speedBoostActive){
                stateTime += delta;
            }
            else{
                stateTime += (delta)*1.5;
            }
        } else {
            stateTime = 0;
        }

        // Update ghosts
        Vector2 playerPosition = new Vector2(characterX, characterY); // Player's position
        float deltaTime = Gdx.graphics.getDeltaTime();

        for (Ghost ghost : ghosts) {
            ghost.update(playerPosition, collisionWalls, deltaTime);
        }

        // Update character position
        characterX += (targetX - characterX) * delta * MOVE_SPEED;
        characterY += (targetY - characterY) * delta * MOVE_SPEED;

        // Update the camera to follow the player
        // Center camera on player
        camera.position.set(characterX + 4, characterY, 0);
        camera.update();
        // Update HUD player and door positions
        hud.setPlayerPosition(new Vector2(characterX, characterY));
        hud.setDoorPosition(new Vector2(DoorCoordinatesX[currentLevel] + 8, DoorCoordinatesY[currentLevel] + 8));
        // Render the map using the camera's viewport
        mapRenderer.setView(camera);
        mapRenderer.render();

        // Rotate door based on level
        if (currentLevel == 3) {
            // Rotate 90 degrees for right-side door
            door.setRotation(270f);
        } else {
            door.setRotation(0);
        }
        doorPosition = new Vector2(DoorCoordinatesX[currentLevel], DoorCoordinatesY[currentLevel]);
        // Determine arrow target based on collected keys
        Vector2 arrowTarget;
        if (collectedKeysCount < requiredKeys) {
            arrowTarget = findNearestKey(playerPosition);
        } else {
            arrowTarget = doorPosition;
        }
        hud.setPlayerPosition(playerPosition);
        hud.updateArrowTarget(arrowTarget);
        // Begin sprite batch
        game.getSpriteBatch().setProjectionMatrix(camera.combined);
        game.getSpriteBatch().begin();
        // Render door
        door.render(game.getSpriteBatch());
        // Update and render SpikeTraps
        for (SpikeTrap trap : spikeTraps) {
            trap.update(delta, new Vector2(characterX, characterY), game.getSFXsound());

            if (trap.isPlayerOnTrap(new Vector2(characterX, characterY))) {
                trap.setHasDealtDamage(true);
                onCharacterHitMax();
            }
        }
        for (SpikeTrap trap : spikeTraps) {
            trap.render(game.getSpriteBatch());
        }
        // Get and draw current character frame
        TextureRegion currentFrame = getCurrentFrame();
        game.getSpriteBatch().draw(currentFrame, characterX, characterY, 8, 16);
        if (speedBoostActive) {
            game.getSpriteBatch().setColor(0.5f, 0f, 1f, 1f); // Purple player
            if (isHit) {
                if ((int) (hitTimer * 10) % 2 == 0) {
                    game.getSpriteBatch().setColor(1, 0, 0, 1);
                } else {
                    game.getSpriteBatch().setColor(0.5f, 0f, 1f, 1f);
                }
            }
        } else {
            if (isHit) {
                if ((int) (hitTimer * 10) % 2 == 0) {
                    game.getSpriteBatch().setColor(1, 0, 0, 1);
                } else {
                    game.getSpriteBatch().setColor(1, 1, 1, 1);
                }
            }
        }
        game.getSpriteBatch().draw(currentFrame, characterX, characterY, 8, 16);
        game.getSpriteBatch().setColor(1, 1, 1, 1);
        // Render ghosts and check damage
        for (Ghost ghost : ghosts) {
            ghost.render(game.getSpriteBatch());
            ghost.update(playerPosition, collisionWalls, deltaTime);
            if (ghost.dealsDamage(playerPosition)) {
                onCharacterHit();
            }
        }
        // Check for game over
        if (hud.getHealth() <= 0) {
            if (heartbeatLoopId != -1) {
                heartbeatSound.stop(heartbeatLoopId);
                heartbeatLoopId = -1;
            }
            deathSound.play(game.getSFXsound());
            game.getSpriteBatch().end();
            game.setScreen(new GameOverScreen(game, currentLevel));
            return;
        }
        // Collect keys
        for (Key key : keys) {
            if (!key.isCollected() && playerIntersects(key.getPosition())) {
                key.collect();
                collectedKeysCount++;
                itemCollectSound.play(game.getSFXsound());
            }
        }
        // Collect hearts
        for (Heart heart : hearts) {
            if (!heart.isCollected() && playerIntersects(heart.getPosition())) {
                if (hud.getHealth() < hud.getMAX_HEALTH()) {
                    hud.increaseHealth(1);
                }
                heart.collect();
                itemCollectSound.play(game.getSFXsound());
            }
            heart.render(game.getSpriteBatch());
        }
        // Update and render hearts
        for (Heart heart : hearts) {
            heart.update(delta);
            heart.render(game.getSpriteBatch());
        }
        for (Shimmer shimmer : shimmers) {
            shimmer.update(delta);
            if (!shimmer.isCollected() && playerIntersects(shimmer.getPosition())) {
                shimmer.collect();
                speedBoostActive = true;
                speedBoostTimer = SPEED_BOOST_DURATION;
                game.getSpriteBatch().setColor(0.5f, 0f, 1f, 1f);
                itemCollectSound.play(game.getSFXsound());
            }
            shimmer.render(game.getSpriteBatch());
        }
        if (speedBoostActive) {
            speedBoostTimer -= delta;
            if (speedBoostTimer <= 0) {
                speedBoostActive = false;
                game.getSpriteBatch().setColor(1, 1, 1, 1);
            }
        }
        // Update door
        if (currentLevel == 4) { // Level 5 (index 4)
            door.update(delta, collectedKeysCount, requiredKeys, game.getSFXsound(), hextechCollected , currentLevel);
        } else {
            door.update(delta, collectedKeysCount, requiredKeys, game.getSFXsound(), true , currentLevel);
        }        hud.setCollectedKeys(collectedKeysCount);
        // Update and render keys
        for (Key key : keys) {
            key.update(delta);
            key.render(game.getSpriteBatch());
        }
        // Update and render skeletons
        for (Skeleton skeleton : Skeletons) {
            skeleton.update(playerPosition, deltaTime, game.getSFXsound());
            skeleton.render(game.getSpriteBatch());
            skeleton.setBoundariesOff(isBoundriesOff);
            skeleton.updateMap(map);
            if (skeleton.dealsDamage(playerPosition)) {
                onCharacterHit();
            }
        }
        // Update and render shields
        for (Shield shield : shields) {
            shield.update(delta);
            if (shield.isCollected(new Vector2(characterX, characterY), 8, 16)) {
                hud.increaseShield(1);
                shields.removeValue(shield, true);
                itemCollectSound.play(game.getSFXsound());
            }
            shield.render(game.getSpriteBatch());
        }
        // Update and render hextechs
        for (Hextech hextech : hextechs) {
            hextech.update(delta);
            if (hextech.isCollected(new Vector2(characterX, characterY), 8, 16)) {
                hextechs.removeValue(hextech, true);
                itemCollectSound.play(game.getSFXsound());
                checkHextechCollection(hextech);
            }
            hextech.render(game.getSpriteBatch());
        }
        // End sprite batch
        game.getSpriteBatch().end();
        // Render red overlay if health is low
        if (hud.getHealth() <= 1) {
            redOverlayTimer += delta * RED_OVERLAY_SPEED; // Increment timer
            float alpha = 0.3f + 0.1f * (float) Math.sin(redOverlayTimer);
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            ShapeRenderer shapeRenderer = new ShapeRenderer();
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(1, 0, 0, alpha);
            shapeRenderer.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            shapeRenderer.end();
            shapeRenderer.dispose();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }
        // Draw HUD
        hud.draw();
    }

    /**
     * Checks if a Hextech has been collected and triggers boundary demolition.
     *
     * @param hextech The collected Hextech object.
     */
    private void checkHextechCollection(Hextech hextech) {
        if (hextech.isCollected(new Vector2(characterX, characterY), 16, 16)) {
            demolishBoundaries();
            if (currentLevel == 4) {
                hextechCollected = true;
            }
        }
    }

    /**
     * Demolishes boundaries by making certain layers invisible and toggling flags.
     */
    private void demolishBoundaries() {
        TiledMapTileLayer boundariesLayer = (TiledMapTileLayer) map.getLayers().get("Boundaries");
        TiledMapTileLayer Decoration2Layer = (TiledMapTileLayer) map.getLayers().get("Decoration2");
        TiledMapTileLayer DecorationLayer = (TiledMapTileLayer) map.getLayers().get("Decoration");
        TiledMapTileLayer pathLayer = (TiledMapTileLayer) map.getLayers().get("path");

        if (boundariesLayer != null) {
            Timer.schedule(new Timer.Task() {
                private int blinkCount = 0;
                private boolean visible = false;

                @Override
                public void run() {
                    visible = !visible;
                    boundariesLayer.setVisible(visible);
                    Decoration2Layer.setVisible(visible);
                    DecorationLayer.setVisible(visible);
                    pathLayer.setVisible(visible);
                    blinkCount++;
                    if (blinkCount >= 8) { // 4 blinks = 8 toggles
                        boundariesLayer.setVisible(false);
                        Decoration2Layer.setVisible(false);
                        DecorationLayer.setVisible(false);
                        pathLayer.setVisible(false);
                        isBoundriesOff = true;
                        System.out.println("Boundaries demolished!");
                        this.cancel();
                    }
                }
            }, 0, 0.7f);
        }
    }

    public boolean isBoundriesOff() {
        return isBoundriesOff;
    }

    /**
     * Handles transitioning to a new level by resetting relevant parameters
     * and initializing level objects.
     */
    public void GoToNewLevelMod() {
        targetX = AtargetX[currentLevel];
        targetY = AtargetY[currentLevel];
        door = new Door(new Vector2(DoorCoordinatesX[currentLevel], DoorCoordinatesY[currentLevel]), doorAnimation);
        door.setOpen(false);
        collectedKeysCount = 0;
        hud.resetHealth();
        hud.resetShield();
        hud.resetTimer();
        initializeLevelObjects();
        hud.setLevelName(levelnames[currentLevel]);
        isBoundriesOff = false;
        door.setRotation(0);
        if (currentLevel == 4) {
            currentDirection = "right";
        } else {
            currentDirection = "up";
        }
        door.setSoundPlayed(false);
        hextechCollected = false;
    }

    /**
     * Determines if the player intersects with a given position.
     *
     * @param position The position to check intersection with.
     * @return {@code true} if intersecting; {@code false} otherwise.
     */
    private boolean playerIntersects(Vector2 position) {
        float playerWidth = 8;
        float playerHeight = 16;
        float targetWidth = 8;
        float targetHeight = 8;
        return characterX < position.x + targetWidth &&
                characterX + playerWidth > position.x &&
                characterY < position.y + targetHeight &&
                characterY + playerHeight > position.y;
    }

    /**
     * Finds the nearest uncollected key to the player.
     *
     * @param playerPosition The player's current position.
     * @return The position of the nearest key, or the door position if all keys are collected.
     */
    private Vector2 findNearestKey(Vector2 playerPosition) {
        Vector2 nearestKey = null;
        float minDistance = Float.MAX_VALUE;

        for (Key key : keys) {
            if (!key.isCollected()) {
                float distance;

                if (currentLevel == 3 || currentLevel == 4) {
                    distance = playerPosition.dst(key.getPosition());
                } else {
                    distance = Math.abs(playerPosition.y - key.getPosition().y);
                }

                if (distance < minDistance) {
                    minDistance = distance;
                    nearestKey = key.getPosition();
                }
            }
        }

        return nearestKey;
    }

    /**
     * Sets up the blur effect rendering.
     */
    private void renderWithBlur() {
        // Center camera on the player
        camera.position.set(characterX, characterY, 0);
        camera.update();

        // Render the game scene to the framebuffer
        frameBuffer.begin();
        ScreenUtils.clear(0, 0, 0, 1);
        mapRenderer.setView(camera);
        mapRenderer.render();
        frameBuffer.end();

        // Apply the blur effect and draw the texture
        game.getSpriteBatch().setShader(blurShader);
        game.getSpriteBatch().begin();
        TextureRegion framebufferTexture = new TextureRegion(frameBuffer.getColorBufferTexture());
        framebufferTexture.flip(false, true); // Flip texture to correct OpenGL coordinates
        game.getSpriteBatch().draw(framebufferTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.getSpriteBatch().end();
        game.getSpriteBatch().setShader(null);
    }


    /**
     * Handles user input for movement, sprinting, and pausing.
     *
     * @param delta The time in seconds since the last render.
     */
    private void handleInput(float delta) {
        // Input handling logic
        float nextX = targetX;
        float nextY = targetY;
        stepTimer += delta;

        // Prioritize movement: Up > Down > Left > Right
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            nextY += MOVE_SPEED * delta;
            if (!isTileBlocked(nextX, nextY)) {
                isMoving = true;
                // Align to the edge of the tile
                targetY = Math.min(nextY, ((int) (nextY / 16)) * 16 + 31);
            } else {
                Gdx.app.log("Movement", "Blocked going up!");
                isMoving = false;
            }
            currentDirection = "up";
        } else if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            nextY -= MOVE_SPEED * delta;
            if (!isTileBlocked(nextX, nextY)) {
                isMoving = true;
                // Align to the edge of the tile
                targetY = Math.max(nextY, ((int) (nextY / 16)) * 16);
            } else {
                Gdx.app.log("Movement", "Blocked going down!");
                isMoving = false;
            }
            currentDirection = "down";
        } else if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            nextX -= MOVE_SPEED * delta;
            if (!isTileBlocked(nextX, nextY)) {
                isMoving = true;
                // Align to the edge of the tile
                targetX = Math.max(nextX, ((int) (nextX / 16)) * 16);
            } else {
                Gdx.app.log("Movement", "Blocked going left!");
                isMoving = false;
            }
            currentDirection = "left";
        } else if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            nextX += MOVE_SPEED * delta;
            if (!isTileBlocked(nextX, nextY)) {
                isMoving = true;
                // Align to the edge of the tile
                targetX = Math.min(nextX, ((int) (nextX / 16)) * 16 + 15);
            } else {
                Gdx.app.log("Movement", "Blocked going right!");
                isMoving = false;
            }
            currentDirection = "right";
        }
        // Update movement flag
        isMoving = (!isTileBlocked(nextX, nextY) && (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.S) ||
                Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.DOWN) ||
                Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)));
        // Handle sprinting
        if (isMoving) {
            if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
                if(!speedBoostActive) {
                    MOVE_SPEED = 80f;
                    stepInterval = FAST_STEP_INTERVAL;
                }
                else {
                    MOVE_SPEED = 80f* 1.2f;
                    stepInterval = FAST_STEP_INTERVAL / 1.2f;
                }
            } else {
                if(!speedBoostActive) {
                    MOVE_SPEED = 65f;
                    stepInterval = NORMAL_STEP_INTERVAL;
                }
                else {
                    MOVE_SPEED = 65f* 1.2f;
                    stepInterval = NORMAL_STEP_INTERVAL / 1.2f;
                }
            }
        }
        // Play step sounds based on movement and interval
        if (isMoving && stepTimer >= stepInterval) {
            if (playRightStep) {
                rightStepSound.play(game.getSFXsound());
            } else {
                leftStepSound.play(game.getSFXsound());
            }
            playRightStep = !playRightStep;
            stepTimer = 0f;
        }
        // Pause toggle
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (settingsMode) {
                // Return to pause menu
                settingsMode = false;
                Gdx.input.setInputProcessor(pauseStage);
            } else {
                paused = !paused;
                Gdx.input.setInputProcessor(paused ? pauseStage : null);

            }
        }
    }

    /**
     * Calculates the star rating based on completion time.
     *
     * @param completionTime The time taken to complete the level.
     * @return The star rating (1, 2, or 3).
     */
    private int calculateStarRating(float completionTime) {
        if (completionTime <= StarRatingTime[currentLevel]) {
            return 3;
        } else if (completionTime <= (StarRatingTime[currentLevel] * 1.5)) {
            return 2;
        } else {
            return 1;
        }
    }

    /**
     * Retrieves the current animation frame based on direction and state time.
     *
     * @return The current {@link TextureRegion} frame.
     */
    private TextureRegion getCurrentFrame() {
        switch (currentDirection) {
            case "down":
                return characterDownAnimation.getKeyFrame(stateTime, true);
            case "up":
                return characterUpAnimation.getKeyFrame(stateTime, true);
            case "left":
                return characterLeftAnimation.getKeyFrame(stateTime, true);
            case "right":
                return characterRightAnimation.getKeyFrame(stateTime, true);
            default:
                return characterDownAnimation.getKeyFrame(0, false);
        }
    }

    /**
     * Called when the application is resized.
     * <p>
     * This method adjusts the camera's viewport to maintain the aspect ratio based on the new width and height.
     * It also updates the viewports of the pause menu and settings screen to ensure they scale appropriately
     * with the new window size.
     * </p>
     *
     * @param width  The new width of the screen in pixels.
     * @param height The new height of the screen in pixels.
     */
    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = 800;
        camera.viewportHeight = 800 * (float) height / width; // Maintain aspect ratio
        camera.update();
        pauseStage.getViewport().update(width, height, true);
        if (settingsMode) {
            settingsScreen.getStage().getViewport().update(width, height, true);
        }
    }

    /**
     * Handles disposing of resources.
     */
    @Override
    public void dispose() {
        map.dispose();
        mapRenderer.dispose();
        hud.dispose();
        pauseStage.dispose(); // Dispose pause stage
        frameBuffer.dispose();
        ghostTexture.dispose();
        keyTexture.dispose();
        doorTexture.dispose();
        skeletonTexture.dispose();
        heartTexture.dispose();
        shieldTexture.dispose();
        HextechTexture.dispose();
        if (heartbeatSound != null) {
            heartbeatSound.dispose();
        }
        // Dispose of other resources as needed
    }

    // Other overridden methods with empty implementations
    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    /**
     * Sets the settings mode flag.
     *
     * @param settingsMode {@code true} to enable settings mode; {@code false} to disable.
     */
    public void setSettingsMode(boolean settingsMode) {
        this.settingsMode = settingsMode;
    }

    /**
     * Retrieves the pause stage.
     *
     * @return The pause stage.
     */
    public Stage getPauseStage() {
        return pauseStage;
    }

}