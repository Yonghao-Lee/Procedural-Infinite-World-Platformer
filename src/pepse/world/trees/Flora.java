package pepse.world.trees;

import danogl.GameObject;
import danogl.components.ScheduledTask;
import danogl.components.Transition;
import danogl.gui.rendering.OvalRenderable;
import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.utils.ColorSupplier;
import pepse.world.Block;
import pepse.world.avatar.Avatar;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Responsible for generating trees and fruits in the game world.
 * Trees consist of a trunk and a canopy of leaves. Fruits can grow on the leaves.
 */
public class Flora {
    private static final Color BASE_TRUNK_COLOR = new Color(100, 50, 20);
    private static final Color BASE_LEAF_COLOR = new Color(50, 200, 30);
    public static final String TRUNK_TAG = "trunk";
    public static final String LEAF_TAG = "leaf";
    public static final String FRUIT_TAG = "fruit";

    private static final float TREE_PROBABILITY = 0.1f;
    private static final float FRUIT_PROBABILITY = 0.15f;
    private static final int MIN_TRUNK_HEIGHT = 5;
    private static final int MAX_TRUNK_HEIGHT = 10;
    private static final int LEAF_CANOPY_SIZE = 3;

    private static final Color FRUIT_COLOR = Color.BLACK;
    static final int FRUIT_ENERGY_BOOST = 10;
    static final float RESPAWN_TIME = 30f; // Seconds

    private final Consumer<Float> addEnergyCallback;
    private final Function<Float, Float> getGroundHeight;
    private final int seed;

    // Map to track eaten fruits {Position : RespawnTime(ms)}
    // Allows persistence of "dead" fruits even when chunks are unloaded, without keeping objects in memory.
    private final Map<Vector2, Long> deadFruits = new HashMap<>();

    /**
     * Constructs a Flora generator.
     * @param getGroundHeight A function that returns the ground height at a given x-coordinate.
     * @param seed Seed for random generation to ensure deterministic results.
     * @param addEnergyCallback Callback to add energy to the avatar when a fruit is eaten.
     */
    public Flora(Function<Float, Float> getGroundHeight, int seed, Consumer<Float> addEnergyCallback) {
        this.getGroundHeight = getGroundHeight;
        this.seed = seed;
        this.addEnergyCallback = addEnergyCallback;
    }

    /**
     * Creates trees (trunks, leaves, and fruits) within a specified X range.
     * @param minX The starting X coordinate.
     * @param maxX The ending X coordinate.
     * @return A list of GameObjects representing the trees components.
     */
    public List<GameObject> createInRange(float minX, float maxX) {
        List<GameObject> trees = new ArrayList<>();
        int firstX = (int) (Math.floor(minX / Block.SIZE) * Block.SIZE);

        for (int x = firstX; x < maxX; x += Block.SIZE) {
            Random random = new Random(java.util.Objects.hash(x, seed));
            if (random.nextFloat() < TREE_PROBABILITY) {
                float groundHeight = getGroundHeight.apply((float) x);
                float roundedGroundHeight = (float) Math.floor(groundHeight / Block.SIZE) * Block.SIZE;
                trees.addAll(createTree(x, roundedGroundHeight, random));
            }
        }
        return trees;
    }

    /**
     * Creates a single tree at a given location.
     * @param x The x-coordinate of the tree.
     * @param groundY The y-coordinate of the ground at this x.
     * @param random Random instance for deterministic generation.
     * @return List of GameObjects composing the tree.
     */
    private List<GameObject> createTree(int x, float groundY, Random random) {
        List<GameObject> treeParts = new ArrayList<>();
        int trunkHeightBlocks = random.nextInt(MAX_TRUNK_HEIGHT - MIN_TRUNK_HEIGHT) + MIN_TRUNK_HEIGHT;
        float trunkTopY = groundY - (trunkHeightBlocks * Block.SIZE);

        // Create Trunk
        for (int i = 0; i < trunkHeightBlocks; i++) {
            Vector2 position = new Vector2(x, groundY - (i + 1) * Block.SIZE);
            Block trunkBlock = new Block(position,
                    new RectangleRenderable(ColorSupplier.approximateColor(BASE_TRUNK_COLOR)));
            trunkBlock.setTag(TRUNK_TAG);
            treeParts.add(trunkBlock);
        }

        // Create Leaves and Fruits
        for (int row = -LEAF_CANOPY_SIZE; row <= LEAF_CANOPY_SIZE; row++) {
            for (int col = -LEAF_CANOPY_SIZE; col <= LEAF_CANOPY_SIZE; col++) {
                Vector2 partPos = new Vector2(x + (col * Block.SIZE), trunkTopY + (row * Block.SIZE));

                if (random.nextFloat() < 0.8f) {
                    Block leaf = new Block(partPos,
                            new RectangleRenderable(ColorSupplier.approximateColor(BASE_LEAF_COLOR)));
                    leaf.physics().setMass(danogl.components.GameObjectPhysics.IMMOVABLE_MASS);
                    leaf.physics().preventIntersectionsFromDirection(null);
                    leaf.setTag(LEAF_TAG);
                    addWindEffect(leaf, random);
                    treeParts.add(leaf);
                }

                if (random.nextFloat() < FRUIT_PROBABILITY) {
                    createFruit(partPos, treeParts);
                }
            }
        }
        return treeParts;
    }

    /**
     * Helper method to create a fruit and handle its persistence logic.
     * Checks if the fruit was recently eaten and should remain hidden.
     * @param partPos The position of the fruit.
     * @param treeParts The list to add the fruit to.
     */
    private void createFruit(Vector2 partPos, List<GameObject> treeParts) {
        // Callback that updates Map when fruit is eaten
        Consumer<Float> onEat = (amount) -> {
            addEnergyCallback.accept(amount);
            // Mark fruit as dead until RESPAWN_TIME from now
            deadFruits.put(partPos, System.currentTimeMillis() + (long)(RESPAWN_TIME * 1000));
        };

        Fruit fruit = new Fruit(partPos, new OvalRenderable(FRUIT_COLOR), onEat);
        fruit.setTag(FRUIT_TAG);
        fruit.physics().setMass(danogl.components.GameObjectPhysics.IMMOVABLE_MASS);
        fruit.physics().preventIntersectionsFromDirection(null);

        // Check persistence: if this fruit is currently "dead"
        if (deadFruits.containsKey(partPos)) {
            long respawnTime = deadFruits.get(partPos);
            long currentTime = System.currentTimeMillis();

            if (currentTime >= respawnTime) {
                // Timer finished while chunk was unloaded -> Clean map, show fruit
                deadFruits.remove(partPos);
            } else {
                // Timer still running -> Create invisible fruit and schedule wake up
                float remainingSeconds = (respawnTime - currentTime) / 1000f;
                fruit.renderer().setOpaqueness(0);

                new ScheduledTask(fruit, remainingSeconds, false, () -> {
                    fruit.renderer().setOpaqueness(1);
                    deadFruits.remove(partPos);
                });
            }
        }

        treeParts.add(fruit);
    }

    /**
     * Adds a wind animation effect to a leaf.
     * @param leaf The leaf GameObject.
     * @param random Random instance for variation.
     */
    private void addWindEffect(GameObject leaf, Random random) {
        new ScheduledTask(leaf, random.nextFloat() * 1.5f, false, () -> {
            new Transition<>(leaf, leaf.renderer()::setRenderableAngle, -5f, 5f,
                    Transition.LINEAR_INTERPOLATOR_FLOAT, 2f + random.nextFloat(),
                    Transition.TransitionType.TRANSITION_BACK_AND_FORTH, null);
            new Transition<>(leaf, width -> leaf.setDimensions(new Vector2(width, Block.SIZE)),
                    (float) Block.SIZE, (float) Block.SIZE + 5,
                    Transition.LINEAR_INTERPOLATOR_FLOAT, 2f + random.nextFloat(),
                    Transition.TransitionType.TRANSITION_BACK_AND_FORTH, null);
        });
    }
}

/**
 * Represents a Fruit object in the game.
 * When collided with the Avatar, it grants energy and disappears for a set time.
 */
class Fruit extends GameObject {
    private final Consumer<Float> onEat;

    public Fruit(Vector2 pos, Renderable renderable, Consumer<Float> onEat) {
        super(pos, Vector2.ONES.mult(Block.SIZE * 0.8f), renderable);
        this.onEat = onEat;
    }

    @Override
    public boolean shouldCollideWith(GameObject other) {
        return other instanceof Avatar;
    }

    @Override
    public void onCollisionEnter(GameObject other, danogl.collisions.Collision collision) {
        super.onCollisionEnter(other, collision);
        // We only trigger logic if the fruit is visible
        if (this.renderer().getOpaqueness() > 0) {
            onEat.accept((float) Flora.FRUIT_ENERGY_BOOST);
            this.renderer().setOpaqueness(0);

            // Local scheduled task for when the chunk stays loaded
            new ScheduledTask(this, Flora.RESPAWN_TIME, false, () -> {
                this.renderer().setOpaqueness(1);
            });
        }
    }
}