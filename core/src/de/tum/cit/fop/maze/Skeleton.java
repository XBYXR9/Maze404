package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;

import java.util.*;

/**
 * Represents a Skeleton enemy in the maze game.
 * <p>
 * The {@code Skeleton} class manages the skeleton's position, movement, animations,
 * state (whether it's following the player), damage dealing, and rendering.
 * Skeletons follow the player when within a certain range and can attack the player
 * if in close proximity, respecting cooldown periods between attacks.
 * </p>
 *
 * <p>
 * Additionally, Skeletons can navigate around obstacles using a simple pathfinding algorithm
 * to pursue the player, provided there is a clear line of sight.
 * </p>
 *
 * @author
 *     Yahya, Kirlin, Eyas
 * @version 1.0
 * @since 2024-12-12
 */

public class Skeleton {
    // The current position of the skeleton in the game world.
    private Vector2 position;
    // The current velocity of the skeleton.
    private Vector2 velocity;
    // The movement speed of the skeleton in units per second.
    private final float SPEED = 55f;
    // Flag indicating whether the skeleton is currently following the player.
    private boolean isFollowing;
    // Flag indicating whether the skeleton's boundaries are turned off.
    private boolean isBoundariesOff = false;
    // Timer to track how long the skeleton has been out of the player's radius.
    private float outOfRadiusTimer = 0f;
    // Maximum duration (in seconds) the skeleton remains out of the player's radius before stopping follow.
    private final float maxOutOfRadiusTime = 5f;
    // Animation representing the skeleton moving upwards.
    private Animation<TextureRegion> animationUp;
    // Animation representing the skeleton moving downwards.
    private Animation<TextureRegion> animationDown;
    // Animation representing the skeleton moving to the left.
    private Animation<TextureRegion> animationLeft;
    // Animation representing the skeleton moving to the right.
    private Animation<TextureRegion> animationRight;
    // Animation representing the skeleton idling.
    private Animation<TextureRegion> animationIdle;
    // The current animation being played based on the skeleton's movement direction.
    private Animation<TextureRegion> currentAnimation;
    // The texture region used when the skeleton is idling.
    private TextureRegion idleFrame;
    // Tracks the state time for animations.
    private float stateTime;
    // Cooldown duration (in seconds) between consecutive attacks.
    private float attackCooldown = 1.0f;
    // Timer to track time elapsed since the last attack was made.
    private float timeSinceLastAttack = 0f;
    // Reference to the boundaries layer of the map for collision detection.
    private TiledMapTileLayer boundaries;
    // Reference to the map containing the skeleton.
    private TiledMap map;
    // Random number generator for pathfinding and other random behaviors.
    private Random random;
    // Sound effect played when the skeleton takes a step to the right.
    private Sound rightStepSound;
    // Sound effect played when the skeleton takes a step to the left.
    private Sound leftStepSound;
    // Flag to toggle between playing right and left step sounds.
    private boolean playRightStep = true;
    // Timer to track the interval between step sounds.
    private float stepTimer = 0f;
    // The interval (in seconds) between step sounds.
    private final float STEP_INTERVAL = 0.2f;
    // Queue representing the path the skeleton should follow.
    private Queue<Vector2> path = new LinkedList<>();
    // Cooldown duration (in seconds) between consecutive pathfinding attempts.
    private float pathfindingCooldown = 0.5f;
    // Timer to track time elapsed since the last pathfinding attempt.
    private float timeSinceLastPathfinding = 0f;
    // The range (in tiles) within which the skeleton will attempt to pathfind towards the player.
    private final int pathfindingRange = 10;
    // The last tile position of the player to detect movement changes.
    private Vector2 lastPlayerTile = null;

    /**
     * Constructs a new {@code Skeleton} at the specified position with the given texture and frame dimensions.
     *
     * @param x           The initial X-coordinate of the skeleton.
     * @param y           The initial Y-coordinate of the skeleton.
     * @param texturePath The file path to the skeleton's texture sprite sheet.
     * @param frameWidth  The width of each frame in the sprite sheet.
     * @param frameHeight The height of each frame in the sprite sheet.
     * @param mapLayer    The map layer containing boundaries for collision detection.
     */
    public Skeleton(float x, float y, String texturePath, int frameWidth, int frameHeight, TiledMap mapLayer) {
        position = new Vector2(x, y);
        velocity = new Vector2(0, 0);
        isFollowing = false;
        this.stateTime = 0f;
        this.map = mapLayer;
        this.random = new Random();
        this.boundaries = (TiledMapTileLayer) map.getLayers().get("Boundaries");

        // Load the texture and split it into frames for animation
        Texture texture = new Texture(texturePath);
        TextureRegion[][] tmpFrames = TextureRegion.split(texture, frameWidth, frameHeight);

        animationDown = createAnimation(tmpFrames, 0, 0, 3);
        animationLeft = createAnimation(tmpFrames, 0, 3, 3);
        animationRight = createAnimation(tmpFrames, 0, 6, 3);
        animationUp = createAnimation(tmpFrames, 0, 9, 3);
        animationIdle = createAnimation(tmpFrames, 0, 1, 1);
        idleFrame = tmpFrames[0][1];
        currentAnimation = animationIdle;
        // Load step sound effects
        rightStepSound = Gdx.audio.newSound(Gdx.files.internal("skeleton_right_step.mp3"));
        leftStepSound = Gdx.audio.newSound(Gdx.files.internal("skeleton_left_step.mp3"));
    }

    /**
     * Creates an animation from a subset of frames in the sprite sheet.
     *
     * @param frames        A 2D array of {@code TextureRegion} representing split frames.
     * @param row           The row in the sprite sheet from which to start the animation.
     * @param startColumn   The starting column in the specified row for the animation frames.
     * @param count         The number of frames to include in the animation.
     * @return A new {@code Animation<TextureRegion>} instance.
     */
    private Animation<TextureRegion> createAnimation(TextureRegion[][] frames, int row, int startColumn, int count) {
        TextureRegion[] animationFrames = new TextureRegion[count];
        for (int i = 0; i < count; i++) {
            animationFrames[i] = frames[row][startColumn + i];
        }
        return new Animation<TextureRegion>(0.1f, animationFrames);
    }

    /**
     * Determines whether pathfinding is needed based on the player's position.
     *
     * @param playerPosition The current position of the player.
     * @return {@code true} if pathfinding is needed; {@code false} otherwise.
     */
    private boolean isPathfindingNeeded(Vector2 playerPosition) {
        Vector2 skeletonTile = new Vector2((int) (position.x / boundaries.getTileWidth()), (int) (position.y / boundaries.getTileHeight()));
        Vector2 playerTile = new Vector2((int) (playerPosition.x / boundaries.getTileWidth()), (int) (playerPosition.y / boundaries.getTileHeight()));

        if (Math.abs(skeletonTile.x - playerTile.x) <= 10 && Math.abs(skeletonTile.y - playerTile.y) <= 10) {
            for (int x = (int) Math.min(skeletonTile.x, playerTile.x); x <= (int) Math.max(skeletonTile.x, playerTile.x); x++) {
                for (int y = (int) Math.min(skeletonTile.y, playerTile.y); y <= (int) Math.max(skeletonTile.y, playerTile.y); y++) {
                    if (isTileBlocked(x * boundaries.getTileWidth(), y * boundaries.getTileHeight())) {
                        return true;
                    }
                }
            }
            return false;
        }
        return true;
    }

    /**
     * Updates the skeleton's state each frame, handling movement, following logic,
     * attack cooldowns, and sound effects.
     *
     * @param playerPosition The current position of the player.
     * @param deltaTime      The time elapsed since the last frame (in seconds).
     * @param sound          The volume at which to play sound effects.
     */
    public void update(Vector2 playerPosition, float deltaTime, float sound) {
        stateTime += deltaTime;
        timeSinceLastAttack += deltaTime;
        stepTimer += deltaTime;
        timeSinceLastPathfinding += deltaTime;

        float distance = position.dst(playerPosition);

        if (distance <= 8f) {
            // Player is very close; stop following and idle
            isFollowing = false;
            velocity.set(0, 0);
            currentAnimation = animationIdle;
            outOfRadiusTimer = 0f;
            return;
        } else if (distance < 40f) {
            // Player is within follow range; start/stay following
            isFollowing = true;
            outOfRadiusTimer = 0f;
        } else {
            // Player is outside follow range; increment the out of radius timer
            outOfRadiusTimer += deltaTime;
            if (outOfRadiusTimer >= maxOutOfRadiusTime) {
                // Skeleton has been out of range for too long; stop following and idle
                isFollowing = false;
                currentAnimation = animationIdle;
                return;
            }
        }

        Vector2 skeletonTile = new Vector2((int) (position.x / boundaries.getTileWidth()), (int) (position.y / boundaries.getTileHeight()));
        Vector2 playerTile = new Vector2((int) (playerPosition.x / boundaries.getTileWidth()), (int) (playerPosition.y / boundaries.getTileHeight()));
        boolean inProximity = Math.abs(skeletonTile.x - playerTile.x) <= 10 && Math.abs(skeletonTile.y - playerTile.y) <= 10;
        boolean hasLOS = inProximity && hasLineOfSight(playerPosition);

        if (isFollowing) {
            if (hasLOS) {
                // Clear existing path
                path.clear();
                // Calculate direction towards the player
                Vector2 direction = playerPosition.cpy().sub(position).nor();
                velocity.set(direction.scl(SPEED * deltaTime));
                Vector2 newPosition = position.cpy().add(velocity);

                int newTileX = (int) (newPosition.x / boundaries.getTileWidth());
                int newTileY = (int) (newPosition.y / boundaries.getTileHeight());

                if (!isTileBlocked(newTileX * boundaries.getTileWidth(), newTileY * boundaries.getTileHeight())) {
                    // Move the skeleton if the next tile is not blocked
                    position.set(newPosition);

                    // Play step sounds based on direction
                    if (stepTimer >= STEP_INTERVAL) {
                        if (playRightStep) {
                            rightStepSound.play(sound);
                        } else {
                            leftStepSound.play(sound);
                        }
                        playRightStep = !playRightStep;
                        stepTimer = 0f;
                    }

                    // Update animation based on movement direction
                    if (Math.abs(velocity.x) > Math.abs(velocity.y)) {
                        currentAnimation = velocity.x > 0 ? animationRight : animationLeft;
                    } else {
                        currentAnimation = velocity.y > 0 ? animationUp : animationDown;
                    }
                } else {
                    // Collision detected; stop movement and idle
                    velocity.set(0, 0);
                    currentAnimation = animationIdle;
                    timeSinceLastPathfinding = pathfindingCooldown;
                }
            } else {
                // Skeleton cannot see the player; attempt pathfinding
                Vector2 currentPlayerTile = new Vector2(
                        (int) (playerPosition.x / boundaries.getTileWidth()),
                        (int) (playerPosition.y / boundaries.getTileHeight())
                );
                if (lastPlayerTile == null || !currentPlayerTile.equals(lastPlayerTile)) {
                    if (timeSinceLastPathfinding >= pathfindingCooldown) {
                        calculatePath(playerPosition);
                        timeSinceLastPathfinding = 0f;
                        lastPlayerTile = currentPlayerTile;
                    }
                }

                if (!path.isEmpty()) {
                    // Follow the path towards the player
                    Vector2 nextTile = path.peek();
                    Vector2 toNext = nextTile.cpy().sub(position);
                    float distanceToNext = toNext.len();
                    float moveDistance = SPEED * deltaTime;

                    // Prevent overshooting by clamping movement
                    if (moveDistance >= distanceToNext) {
                        // Snap to tile center if within reach
                        position.set(nextTile);
                        // Remove the reached tile from the path
                        path.poll();

                        // Immediately check next tile if available
                        if (!path.isEmpty()) {
                            nextTile = path.peek();
                            toNext = nextTile.cpy().sub(position);
                        }
                    } else {
                        // Move exact needed distance
                        position.add(toNext.nor().scl(moveDistance));
                    }

                    velocity.set(toNext.nor().scl(SPEED * deltaTime));

                    // Play step sounds based on movement direction
                    if (stepTimer >= STEP_INTERVAL) {
                        (playRightStep ? rightStepSound : leftStepSound).play(sound);
                        playRightStep = !playRightStep;
                        stepTimer = 0f;
                    }

                    // Update animation based on movement direction
                    if (Math.abs(velocity.x) > Math.abs(velocity.y)) {
                        currentAnimation = velocity.x > 0 ? animationRight : animationLeft;
                    } else {
                        currentAnimation = velocity.y > 0 ? animationUp : animationDown;
                    }
                } else {
                    // No path found; idle animation
                    velocity.setZero();
                    currentAnimation = animationIdle;
                }
            }
        }
    }

    /**
     * Determines if the skeleton has a line of sight (LOS) to the player.
     *
     * @param targetPosition The position of the player.
     * @return {@code true} if there is a clear LOS; {@code false} otherwise.
     */
    private boolean hasLineOfSight(Vector2 targetPosition) {
        int x0 = (int) (position.x / boundaries.getTileWidth());
        int y0 = (int) (position.y / boundaries.getTileHeight());
        int x1 = (int) (targetPosition.x / boundaries.getTileWidth());
        int y1 = (int) (targetPosition.y / boundaries.getTileHeight());

        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        while (true) {
            if (x0 == x1 && y0 == y1) break;

            if (isTileBlocked(x0 * boundaries.getTileWidth(), y0 * boundaries.getTileHeight())) {
                return false;
            }

            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }
        return true;
    }


    /**
     * Calculates the path from the skeleton to the player's position using a simple pathfinding algorithm.
     *
     * @param targetPosition The current position of the player.
     */
    private void calculatePath(Vector2 targetPosition) {
        path.clear();

        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingDouble(n -> n.cost));
        HashSet<Vector2> closedSet = new HashSet<>();

        // Convert current position to tile coordinates
        Vector2 startTile = new Vector2(
                (int) (position.x / boundaries.getTileWidth()),
                (int) (position.y / boundaries.getTileHeight())
        );
        Vector2 targetTile = new Vector2(
                (int) (targetPosition.x / boundaries.getTileWidth()),
                (int) (targetPosition.y / boundaries.getTileHeight())
        );

        if (startTile.equals(targetTile)) return;

        openSet.add(new Node(startTile, 0, startTile.dst(targetTile), null));

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();

            if (current.position.equals(targetTile)) {
                // Reconstruct path with correct tile centers
                while (current != null) {
                    path.add(new Vector2(
                            current.position.x * boundaries.getTileWidth() + boundaries.getTileWidth() / 2,
                            current.position.y * boundaries.getTileHeight() + boundaries.getTileHeight() / 2 // Fixed Y-offset
                    ));
                    current = current.parent;
                }
                Collections.reverse((List<?>) path);
                return;
            }

            closedSet.add(current.position);

            // Check neighbors in all directions
            for (Vector2 direction : Arrays.asList(
                    new Vector2(0, 1), new Vector2(0, -1),
                    new Vector2(1, 0), new Vector2(-1, 0)
            )) {
                Vector2 neighbor = current.position.cpy().add(direction);

                // Skip blocked or already checked tiles
                if (closedSet.contains(neighbor) ||
                        isTileBlocked(neighbor.x * boundaries.getTileWidth(), neighbor.y * boundaries.getTileHeight())) {
                    continue;
                }
                // Uniform cost for grid movement
                float newGCost = current.gCost + 1;
                Node existingNode = findNodeInOpenSet(openSet, neighbor);

                if (existingNode == null || newGCost < existingNode.gCost) {
                    if (existingNode != null) openSet.remove(existingNode);
                    openSet.add(new Node(neighbor, newGCost, neighbor.dst(targetTile), current));
                }
            }
        }
    }

    /**
     * Finds a node in the open set based on its position.
     *
     * @param openSet     The priority queue of nodes to search.
     * @param position    The position of the node to find.
     * @return The {@link Node} if found; {@code null} otherwise.
     */
    private Node findNodeInOpenSet(PriorityQueue<Node> openSet, Vector2 position) {
        for (Node node : openSet) {
            if (node.position.equals(position)) return node;
        }
        return null;
    }

    /**
     * Checks whether a tile at the specified coordinates is blocked.
     *
     * @param x The X-coordinate of the tile's position.
     * @param y The Y-coordinate of the tile's position.
     * @return {@code true} if the tile is blocked; {@code false} otherwise.
     */
    private boolean isTileBlocked(float x, float y) {
        TiledMapTileLayer boundariesLayer = (TiledMapTileLayer) map.getLayers().get("Boundaries");
        if (isBoundariesOff) {
            return false;
        }

        int tileX = (int) (x / boundariesLayer.getTileWidth());
        int tileY = (int) (y / boundariesLayer.getTileHeight());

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

        return false;
    }

    /**
     * Sets whether the skeleton's boundaries are turned off.
     *
     * @param boundariesOff {@code true} to turn off boundaries; {@code false} to enable them.
     */
    public void setBoundariesOff(boolean boundariesOff) {
        isBoundariesOff = boundariesOff;
    }

    /**
     * Determines whether the skeleton can deal damage to the player based on proximity and cooldown.
     *
     * @param playerPosition The current position of the player.
     * @return {@code true} if the skeleton deals damage; {@code false} otherwise.
     */
    public boolean dealsDamage(Vector2 playerPosition) {
        if (timeSinceLastAttack >= attackCooldown && position.dst(playerPosition) <= 12) {
            timeSinceLastAttack = 0f;
            return true;
        }
        return false;
    }

    /**
     * Renders the skeleton on the screen using the specified {@code SpriteBatch}.
     *
     * @param batch The {@code SpriteBatch} used for rendering.
     */
    public void render(SpriteBatch batch) {
        if (currentAnimation != null) {
            TextureRegion currentFrame = currentAnimation.getKeyFrame(stateTime, true);
            batch.draw(currentFrame, position.x, position.y, 10, 10);
        } else {
            batch.draw(idleFrame, position.x, position.y, 10, 10);
        }
    }

    /**
     * Retrieves the current position of the skeleton.
     *
     * @return The {@link Vector2} representing the skeleton's position.
     */
    public Vector2 getPosition() {
        return position;
    }

    /**
     * Updates the map associated with the skeleton.
     *
     * @param map The new {@link TiledMap} to associate with the skeleton.
     */
    public void updateMap(TiledMap map) {
        this.map = map;
    }

    /**
     * Represents a node in the pathfinding algorithm.
     */
    private static class Node {
        Vector2 position;
        // Cost from start to the current node
        float gCost;
        // Heuristic cost from the current node to the target
        float hCost;
        // Total cost (gCost + hCost)
        float cost;
        Node parent;

        /**
         * Constructs a new {@code Node} instance.
         *
         * @param position The position of the node.
         * @param gCost    The cost from the start node to this node.
         * @param hCost    The heuristic cost from this node to the target.
         * @param parent   The parent node that led to this node.
         */
        Node(Vector2 position, float gCost, float hCost, Node parent) {
            this.position = position;
            this.gCost = gCost;
            this.hCost = hCost;
            this.cost = gCost + hCost;
            this.parent = parent;
        }
    }
}
