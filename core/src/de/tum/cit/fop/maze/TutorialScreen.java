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


/**
 * The TutorialScreen class represents the screen displayed during the tutorial level of the game.
 * It handles the rendering, input, and logic for the tutorial level, including player movement,
 * collision detection, and interactions with game objects like keys, hearts, and shields.
 *
 * <p>This class extends the {@link Screen} class from LibGDX and is responsible for managing
 * the game state during the tutorial level.</p>
 *
 * @author Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */
public class TutorialScreen implements Screen {
    private MazeRunnerGame game;
    private OrthographicCamera camera;
    private Animation<TextureRegion> characterDownAnimation, characterUpAnimation, characterLeftAnimation, characterRightAnimation;
    private float stateTime;
    private float characterX = 1, characterY = 1; // Character position
    private String currentDirection = "up"; // Default direction
    private float MOVE_SPEED = 65f; // Pixels per second
    private boolean isMoving = true; // Tracks if the character is moving
    float mapX, mapY;
    private Array<Rectangle> collisionWalls = new Array<>();
    private Texture keyTexture;
    private Texture doorTexture;
    private Array<Key> keys;
    private Door door;
    private int collectedKeysCount = 0;
    private final int requiredKeys = 3;
    private Animation<TextureRegion> doorAnimation;
    private float targetX = 100, targetY = 1;
    private Array<Heart> hearts;
    private Texture heartTexture;
    private Array<Shield> shields;
    private Texture shieldTexture;
    private boolean isBoundriesOff = false;
    private boolean isHit = false;
    private float hitTimer = 0f;
    private Vector2 doorPosition;
    private Sound itemCollectSound;
    private Sound levelCompleteSound;
    private Sound rightStepSound;
    private Sound leftStepSound;
    private Sound hitSound;
    private Sound heartbeatSound;
    private Sound deathSound;
    private long heartbeatLoopId = -1;
    private float stepTimer = 0f;
    private ShapeRenderer shapeRenderer;
    private final float NORMAL_STEP_INTERVAL = 0.3f;
    private final float FAST_STEP_INTERVAL = 0.15f;
    private float stepInterval = NORMAL_STEP_INTERVAL;
    private boolean playRightStep = true;
    private float redOverlayTimer = 0f;
    private final float RED_OVERLAY_SPEED = 1f;
    private float DoorCoordinatesY = 168;
    private float DoorCoordinatesX = 88;
    // Tiled map and renderer
    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private boolean paused = false;
    private Stage pauseStage; // Stage for pause menu
    private FrameBuffer frameBuffer;
    private boolean PlayerFullHealth = false;
    private boolean PlayerGotShield = false;
    private boolean DoorOpened = false;
    private boolean TutorialStarted = false;
    private Sound Button;
    private boolean settingsMode = false;
    private SettingsScreen settingsScreen;

    private ShaderProgram blurShader;
    private float timer = 0;
    // HUD for UI elements
    private HUD hud;

    /**
     * Constructs a new TutorialScreen with the specified game instance.
     *
     * @param game the MazeRunnerGame instance
     */
    public TutorialScreen(MazeRunnerGame game) {
        this.game = game;
        this.keys = new Array<>();
        this.hearts = new Array<>();
        this.shields = new Array<>();
        this.settingsScreen = new SettingsScreen(game);
        loadLevel("level-0.tmx");
        hud = new HUD(game.getSpriteBatch(), new Vector2(characterX, characterY), new Vector2(DoorCoordinatesX,DoorCoordinatesY));
        setupPauseMenu(); // Setup the pause menu
        setupBlurEffect();// Setup blur effect for pause menu
        GoToNewLevelMod();
    }

    /**
     * Checks if a tile at the specified coordinates is blocked.
     *
     * @param x the x-coordinate of the tile
     * @param y the y-coordinate of the tile
     * @return true if the tile is blocked, false otherwise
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
            Rectangle doorBounds = new Rectangle(DoorCoordinatesX+8, DoorCoordinatesY+8, 16, 16); // Door dimensions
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
     * Loads the specified level file.
     *
     * @param levelFile the name of the level file to load
     */
    public void loadLevel(String levelFile) {
        if (map != null) {
            map.dispose();
            mapRenderer.dispose();
        }
        map = new TmxMapLoader().load("maps/" + levelFile);
        mapRenderer = new OrthogonalTiledMapRenderer(map);
        calculateMapSize();
    }

    /**
     * Calculates the size of the map in pixels.
     */
    private void calculateMapSize() {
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
     * Loads collision objects from the map.
     */
    private void loadCollisions() {
        collisionWalls.clear();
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
     * Sets up the pause menu with buttons for resuming, retrying, accessing settings, and exiting to the main menu.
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
                game.setScreen(new de.tum.cit.fop.maze.TutorialScreen(game));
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
     * Called when this screen becomes the current screen for the game.
     */
    @Override
    public void show() {
        game.startGame();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 600);
        camera.zoom = 0.15f;
        loadCharacterAnimation();
        keys = new Array<>();
        keyTexture = new Texture("key.png");
        doorTexture = new Texture("door_animation.png");
        heartTexture = new Texture("floatingheart.png");
        shieldTexture = new Texture("shield.png");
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
        for (int i =0 ; i<3; i++){
            doorFrames.add(new TextureRegion(doorTexture, i * 16, 0, 16, 16));
        }
        doorAnimation = new Animation<>(0.1f, doorFrames);
        door = new Door(new Vector2(DoorCoordinatesX, DoorCoordinatesY), doorAnimation);
    }

    /**
     * Loads the character animation frames from the sprite sheet.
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
     * Checks if the player is at the end door.
     *
     * @param x the x-coordinate of the player
     * @param y the y-coordinate of the player
     * @return true if the player is at the end door, false otherwise
     */
    public boolean EndDoor(float x, float y) {
        float hitboxWidth = 3;
        float hitboxHeight = 4;
        float[] cornersX = {x, x + hitboxWidth - 1};
        float[] cornersY = {y, y + hitboxHeight - 1};
        float doorX = DoorCoordinatesX + 2;
        float doorY = DoorCoordinatesY + 1;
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
     * Called when the screen should render itself.
     *
     * @param delta the time in seconds since the last render
     */
    @Override
    public void render(float delta) {
        // Adjust camera zoom
        if(camera.zoom <= 0.4f && Gdx.input.isKeyPressed(Input.Keys.E))
        {
            camera.zoom *= 1.1f;
        }
        if( camera.zoom >= 0.1f && Gdx.input.isKeyPressed(Input.Keys.Q))
        {
            camera.zoom *= 0.9f;
        }
        // Update game settings
        game.setGameVolume(game.getVolume());
        game.setGameMusicMuted(game.isMusicMuted());
        // Clear the screen
        ScreenUtils.clear(0, 0, 0, 1);
        if (paused) {
            if (settingsMode) {
                settingsScreen.render(delta); // Render the settings screen if in settings mode
                return;
            }

            // Ensure the camera is positioned above the player
            camera.position.set(characterX + 4, characterY , 0); // Adjust the `+50` as needed for offset
            camera.update();

            renderWithBlur(); // Render the blurred background
            pauseStage.act(delta); // Update the stage
            pauseStage.draw(); // Draw the pause menu
            return; // Skip game rendering when paused


        }
        if (EndDoor(characterX, characterY)) {
            hud.resetHealth();
            if (heartbeatLoopId != -1) {
                heartbeatSound.stop();
                heartbeatLoopId = -1;
            }
            levelCompleteSound.play(game.getSFXsound());
            float completionTime = hud.getElapsedTime(); // Add a method in HUD to get elapsed time
            int starRating = calculateStarRating(completionTime);
            if (EndDoor(characterX, characterY)) {
                game.setScreen(new TutorialCompleted(game, starRating , hud.getTimeString()));
                return;
            }
        }
        if(hud.getHealth() == 3 && !PlayerFullHealth && TutorialStarted){
            hud.setFadeMessage("Nice now that you are fully healed take this shield" , 5);
            PlayerFullHealth = true;
            Timer.schedule(new Timer.Task() {
                @Override
                public void run() {
                    shields.add(new Shield(new Vector2(102, 56), "shield.png"));
                }
            }, 3);
        }
        if(hud.getShield() == 1 && !PlayerGotShield){
            hud.setFadeMessage("The shield adds 1 shield to your Shield bar" , 5);
            PlayerGotShield = true;
            Timer.schedule(new Timer.Task() {
                @Override
                public void run() {
                    hud.setFadeMessage("Now Collect the 3 keys to open the door" , 5);
                    Timer.schedule(new Timer.Task() {
                        @Override
                        public void run() {
                            keys.add(new Key(new Vector2(20, 20), "key.png", 8, 8));
                            keys.add(new Key(new Vector2(164, 86), "key.png", 8, 8));
                            keys.add(new Key(new Vector2(20, 132), "key.png", 8, 8));
                            Timer.schedule(new Timer.Task() {
                                @Override
                                public void run() {
                                    hud.setFadeMessage("You can also hold shift to sprint!" , 5);
                                }
                            }, 3);
                        }
                    }, 3);
                }
            }, 4);

        }
        // Handle player actions and interactions
        handleInput(delta);
        if (isHit) {
            hitTimer -= Gdx.graphics.getDeltaTime();
            if (hitTimer <= 0) {
                isHit = false;
            }
        }
        if (hud.getHealth() == 1 && heartbeatLoopId == -1) {
            heartbeatLoopId = heartbeatSound.loop(game.getSFXsound());
        }
        else if (hud.getHealth() > 1 && heartbeatLoopId != -1) {
            heartbeatSound.stop(heartbeatLoopId);
            heartbeatLoopId = -1;
        }

        if (isMoving) {
            if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
                stateTime += delta * 1.2;
            }
            else {
                stateTime += delta;
            }
        } else {
            stateTime = 0;
        }
        Vector2 playerPosition = new Vector2(characterX, characterY); // Player's position
        float deltaTime = Gdx.graphics.getDeltaTime();


        characterX += (targetX - characterX) * delta * MOVE_SPEED;
        characterY += (targetY - characterY) * delta * MOVE_SPEED;

        // Update the camera to follow the player
        camera.position.set(characterX, characterY, 0); // Center camera on player
        camera.update();
        hud.setPlayerPosition(new Vector2(characterX, characterY));
        hud.setDoorPosition(new Vector2(DoorCoordinatesX +8, DoorCoordinatesY +8));
        // Render the map using the camera's viewport
        mapRenderer.setView(camera);
        mapRenderer.render();
        doorPosition = new Vector2(DoorCoordinatesX, DoorCoordinatesY);
        Vector2 arrowTarget;
        if (collectedKeysCount < requiredKeys) {
            arrowTarget = findNearestKey(playerPosition);
        } else {
            arrowTarget = doorPosition;
        }
        if (collectedKeysCount == 3 && !DoorOpened){
            DoorOpened = true;
            hud.setFadeMessage("The door is now open!", 3f);
        }
        hud.setPlayerPosition(playerPosition);
        hud.updateArrowTarget(arrowTarget);

        game.getSpriteBatch().setProjectionMatrix(camera.combined);
        game.getSpriteBatch().begin();
        door.render(game.getSpriteBatch());
        TextureRegion currentFrame = getCurrentFrame();
        if (isHit) {
            if ((int) (hitTimer * 10) % 2 == 0) {
                game.getSpriteBatch().setColor(1, 0, 0, 1);
            } else {
                game.getSpriteBatch().setColor(1, 1, 1, 1);
            }
        }
        game.getSpriteBatch().draw(currentFrame, characterX, characterY, 8, 16);
        game.getSpriteBatch().setColor(1, 1, 1, 1);
        for (Key key : keys) {
            if (!key.isCollected() && playerIntersects(key.getPosition())) {
                key.collect();
                collectedKeysCount++;
                itemCollectSound.play(game.getSFXsound());
            }
        }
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
        for (Heart heart : hearts) {
            heart.update(delta);
            heart.render(game.getSpriteBatch());
        }
        door.update(delta, collectedKeysCount, requiredKeys , game.getSFXsound(),true , 0);
        hud.setCollectedKeys(collectedKeysCount);
        for (Key key : keys) {
            key.update(delta);
            key.render(game.getSpriteBatch());
        }

        for (Shield shield : shields) {
            shield.update(delta);
            if (shield.isCollected(new Vector2(characterX, characterY), 8, 16)) {
                hud.increaseShield(1);
                shields.removeValue(shield, true);
                itemCollectSound.play(game.getSFXsound());
            }
            shield.render(game.getSpriteBatch());
        }
        game.getSpriteBatch().end();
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
        hud.draw();
    }

    public void GoToNewLevelMod(){
        door = new Door(new Vector2(DoorCoordinatesX, DoorCoordinatesY), doorAnimation);
        door.setOpen(false);
        collectedKeysCount = 0;
        hud.resetHealth();
        hud.resetShield();
        hud.resetTimer();
        hud.setLevelName("Tutorial Level!");
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                hud.setHealth(1);
                hud.setFadeMessage("Collect the 2 hearts to fill your health bar!" , 5);
                TutorialStarted = true;
                Timer.schedule(new Timer.Task() {
                    @Override
                    public void run() {
                        hearts.add(new Heart(new Vector2(100, 40), "floatingheart.png", 16, 16));
                        hearts.add(new Heart(new Vector2(86, 40), "floatingheart.png", 16, 16));
                    }
                }, 3);
            }
        }, 2);
        isBoundriesOff = false;
        door.setRotation(0);
        door.setSoundPlayed(false);
    }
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
    private Vector2 findNearestKey(Vector2 playerPosition) {
        Vector2 nearestKey = null;
        float minDistance = Float.MAX_VALUE;
        for (Key key : keys) {
            if (!key.isCollected()) {
                float distance = Math.abs(playerPosition.y - key.getPosition().y);
                if (distance < minDistance) {
                    minDistance = distance;
                    nearestKey = key.getPosition();
                }
            }
        }
        return nearestKey;
    }

    private void handleInput(float delta) {
        float nextX = targetX;
        float nextY = targetY;
        stepTimer += delta;

        // Prioritize movement: Up > Down > Left > Right
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            nextY += MOVE_SPEED * delta;
            if (!isTileBlocked(nextX, nextY)) {
                isMoving = true;
                targetY = Math.min(nextY, ((int)(nextY / 16)) * 16 + 31); // Align to the edge of the tile
            } else {
                Gdx.app.log("Movement", "Blocked going up!");
                isMoving = false;
            }
            currentDirection = "up";
        } else if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            nextY -= MOVE_SPEED * delta;
            if (!isTileBlocked(nextX, nextY)) {
                isMoving = true;
                targetY = Math.max(nextY, ((int)(nextY / 16)) * 16); // Align to the edge of the tile
            } else {
                Gdx.app.log("Movement", "Blocked going down!");
                isMoving = false;
            }
            currentDirection = "down";
        } else if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            nextX -= MOVE_SPEED * delta;
            if (!isTileBlocked(nextX, nextY)) {
                isMoving = true;
                targetX = Math.max(nextX, ((int)(nextX / 16)) * 16); // Align to the edge of the tile
            } else {
                Gdx.app.log("Movement", "Blocked going left!");
                isMoving = false;
            }
            currentDirection = "left";
        } else if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT))
        {
            nextX += MOVE_SPEED * delta;
            if (!isTileBlocked(nextX, nextY)) {
                isMoving = true;
                targetX = Math.min(nextX, ((int)(nextX / 16)) * 16 + 15); // Align to the edge of the tile
            } else {
                Gdx.app.log("Movement", "Blocked going right!");
                isMoving = false;
            }
            currentDirection = "right";
        }

        isMoving = (!isTileBlocked(nextX,nextY) &&(Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.S) ||
                Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.DOWN) ||
                Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)));
        if (isMoving) {
            if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
                MOVE_SPEED = 80f;
                stepInterval = FAST_STEP_INTERVAL;
            }
            else
            {
                MOVE_SPEED = 65f;
                stepInterval = NORMAL_STEP_INTERVAL;
            }
        }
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
                settingsMode = false; // Return to pause menu
                Gdx.input.setInputProcessor(pauseStage);
            } else {
                paused = !paused;
                Gdx.input.setInputProcessor(paused ? pauseStage : null);
            }
        }
    }
    private int calculateStarRating(float completionTime) {
        if (completionTime <= 9999) {
            return 3;
        } else if (completionTime <= (999 * 1.5)) {
            return 2;
        } else {
            return 1;
        }
    }
    private void renderWithBlur() {
        // Step 1: Ensure the camera is centered above the player
        camera.position.set(characterX, characterY, 0); // Center camera on the player
        camera.update();

        // Step 2: Render the game scene to the framebuffer
        frameBuffer.begin();
        ScreenUtils.clear(0, 0, 0, 1);
        mapRenderer.setView(camera);
        mapRenderer.render();
        frameBuffer.end();

        // Step 3: Apply the blur effect and draw the texture
        game.getSpriteBatch().setShader(blurShader);
        game.getSpriteBatch().begin();
        TextureRegion framebufferTexture = new TextureRegion(frameBuffer.getColorBufferTexture());
        framebufferTexture.flip(false, true); // Flip texture to correct OpenGL coordinates
        game.getSpriteBatch().draw(framebufferTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.getSpriteBatch().end();
        game.getSpriteBatch().setShader(null);
    }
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
    public void setSettingsMode(boolean settingsMode) {
        this.settingsMode = settingsMode;
    }


    @Override
    public void dispose() {
        map.dispose();
        mapRenderer.dispose();
        hud.dispose();
        pauseStage.dispose(); // Dispose pause stage
        frameBuffer.dispose();
        keyTexture.dispose();
        doorTexture.dispose();
        heartTexture.dispose();
        shieldTexture.dispose();
        if (heartbeatSound != null) {
            heartbeatSound.dispose();
        }
    }
    public Stage getPauseStage() {
        return pauseStage;
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}
}
