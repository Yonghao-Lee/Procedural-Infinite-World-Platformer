package pepse.world;

import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.utils.ColorSupplier;
import pepse.utils.NoiseGenerator;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
/**
 * Responsible for generating the ground (terrain) of the game world.
 * Uses procedural noise to determine ground height at different X coordinates.
 */
public class Terrain {

    private static final Color BASE_GROUND_COLOR = new Color(212, 123, 74);
    private static final int GROUND_DEPTH = 20;
    public static final String TOP_GROUND_TAG = "top ground";
    public static final String UNDER_GROUND_TAG = "under ground";
    private static final int NOISE_FACTOR = 7;
    public static final float GROUND_AT_ZERO_FACTOR = (float) 2 / 3;
    private final float groundHeightAtX0;

    private final NoiseGenerator noiseGenerator;
    /**
     * Constructs a Terrain generator.
     * @param windowDimensions Dimensions of the game window.
     * @param seed Seed for the noise generator to ensure consistency.
     */
    public Terrain(Vector2 windowDimensions, int seed){
        groundHeightAtX0 = GROUND_AT_ZERO_FACTOR * windowDimensions.y();
        this.noiseGenerator = new NoiseGenerator(seed, (int) groundHeightAtX0);
    }
    /**
     * Calculates the ground height at a specific X coordinate using Perlin noise.
     * @param x The X coordinate in the world.
     * @return The Y coordinate of the ground surface at x.
     */
    public float groundHeightAt(float x) {
        float noise = (float) noiseGenerator.noise(x, Block.SIZE * NOISE_FACTOR);
        return groundHeightAtX0 + noise;
    }
    /**
     * Creates all ground blocks within a specified X range.
     * @param minX Starting X coordinate.
     * @param maxX Ending X coordinate.
     * @return A list of Block objects representing the terrain in that range.
     */
    public List<Block> createInRange(float minX, float maxX){
        List<Block> blocks = new ArrayList<>();

        int startX = (int) minX - (int) minX % Block.SIZE;
        int endX = (int) maxX - (int) maxX % Block.SIZE;

        for (int x = startX; x < endX; x+=Block.SIZE){

            int startY = (int) groundHeightAt(x);
            startY = startY - startY % Block.SIZE;
            int endY = startY + Block.SIZE * GROUND_DEPTH;

            for (int y=startY; y<endY; y+=Block.SIZE){
                Vector2 blockPosition = new Vector2(x,y);
                Renderable blockRenderable =
                        new RectangleRenderable(ColorSupplier.approximateColor(BASE_GROUND_COLOR));
                Block block = new Block(blockPosition, blockRenderable);
                if (y == startY){
                    block.setTag(TOP_GROUND_TAG);
                }
                else{
                    block.setTag(UNDER_GROUND_TAG);
                }
                blocks.add(block);
            }
        }
        return blocks;
    }
}
