package pepse;

import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.gui.ImageReader;
import danogl.gui.SoundReader;
import danogl.gui.UserInputListener;
import danogl.gui.WindowController;
import danogl.gui.rendering.Camera;
import danogl.util.Vector2;
import pepse.world.Sky;
import pepse.world.Terrain;
import pepse.world.avatar.Avatar;
import pepse.world.avatar.EnergyIndicator;
import pepse.world.daynight.Sun;
import pepse.world.trees.Flora;
import pepse.world.daynight.Night;
import pepse.world.daynight.SunHalo;

import java.util.ArrayList;
import java.util.List;

/**
 * Game Manager for the Pepse game, which features a single character platforming in a procedurally
 * generated world with a dynamic day night cycle, filled with trees.
 */
public class    PepseGameManager extends GameManager {

    private static final int UNDER_GROUND_LAYER = Layer.STATIC_OBJECTS-1;
    private static final int TOP_GROUND_LAYER = Layer.STATIC_OBJECTS;
    private static final int SEED = 1;
    public static final int DAY_CYCLE_LENGTH = 30;
    private Vector2 windowDimensions;
    private Avatar avatar;
    private int chunk;
    private Terrain terrain;
    private Flora flora;
    private List<GameObject> currentChunk;
    private List<GameObject> rightChunk;
    private List<GameObject> leftChunk;

    public PepseGameManager(String windowTitle, Vector2 windowDimensions) {
        super(windowTitle, windowDimensions);
    }

    /**
     * Initializes the Pepse game, setting the land and avatar in place for play
     * @param imageReader Contains a single method: readImage, which reads an image from disk.
     *                 See its documentation for help.
     * @param soundReader Contains a single method: readSound, which reads a wav file from
     *                    disk. See its documentation for help.
     * @param inputListener Contains a single method: isKeyPressed, which returns whether
     *                      a given key is currently pressed by the user or not. See its
     *                      documentation.
     * @param windowController Contains an array of helpful, self-explanatory methods
     *                         concerning the window.
     */
    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader,
                               UserInputListener inputListener, WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);

        windowDimensions = windowController.getWindowDimensions();

        // set layer collision rules for top and bottom ground
        // the two ground layers should not collide, and the foreground elements should collide with both
        gameObjects().layers().shouldLayersCollide(UNDER_GROUND_LAYER, TOP_GROUND_LAYER, false);
        gameObjects().layers().shouldLayersCollide(TOP_GROUND_LAYER, TOP_GROUND_LAYER, false);
        gameObjects().layers().shouldLayersCollide(UNDER_GROUND_LAYER, UNDER_GROUND_LAYER, false);
        gameObjects().layers().shouldLayersCollide(UNDER_GROUND_LAYER, Layer.FOREGROUND, false);
        gameObjects().layers().shouldLayersCollide(UNDER_GROUND_LAYER, Layer.BACKGROUND, false);
        gameObjects().layers().shouldLayersCollide(UNDER_GROUND_LAYER, Layer.FOREGROUND, false);
        gameObjects().layers().shouldLayersCollide(TOP_GROUND_LAYER, Layer.FOREGROUND, true);

        // initialize sky
        GameObject sky = Sky.create(windowController.getWindowDimensions());
        gameObjects().addGameObject(sky, Layer.BACKGROUND);

        // Initialize night
        GameObject night = Night.create(windowDimensions, DAY_CYCLE_LENGTH); // 30 second cycle
        gameObjects().addGameObject(night, Layer.FOREGROUND);

        // initialize sun
        GameObject sun = Sun.create(windowController.getWindowDimensions(), DAY_CYCLE_LENGTH);
        gameObjects().addGameObject(sun, Layer.BACKGROUND);

        // Initialize sunHalo
        GameObject sunHalo = SunHalo.create(sun);
        gameObjects().addGameObject(sunHalo, Layer.BACKGROUND);

        // initialize energy indicator
        EnergyIndicator energyIndicator = new EnergyIndicator(new Vector2(10, 10));
        gameObjects().addGameObject(energyIndicator, Layer.FOREGROUND);
        energyIndicator.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);

        // initialize terrain
        terrain = new Terrain(windowDimensions, SEED);


        // initialize avatar
        Vector2 avatarPos = new Vector2(0, terrain.groundHeightAt(0) - 100);
        avatar = new Avatar(avatarPos, inputListener, imageReader, energyIndicator::updateEnergy);
        gameObjects().addGameObject(avatar, Layer.FOREGROUND);
        setCamera(new Camera(avatar, Vector2.ZERO, windowController.getWindowDimensions(),
                windowController.getWindowDimensions()));

        // initialize flora
        flora = new Flora(terrain::groundHeightAt, SEED, avatar::addEnergy);


        // initialize Chunks
        chunk = 0;
        int chunkSize = (int) windowDimensions.x()/2;
//        int chunkSize = 100;
        leftChunk = worldElementsInRange((chunk-1) * chunkSize, (chunk) * chunkSize);
        addChunk(leftChunk);
        currentChunk = worldElementsInRange(chunk*chunkSize, (chunk+1)*chunkSize);
        addChunk(currentChunk);
        rightChunk = worldElementsInRange((chunk+1) * chunkSize, (chunk+2) * chunkSize);
        addChunk(rightChunk);



    }

    /**
     * checks if new chunks need to be loaded and out of view chunks unloaded. if so, the old objects are
     * removed from the game object collection and the new ones are put in.
     * a chunk is half the size of the screen (on the x-axis) and at any point in time exactly 3 are loaded
     * at once.
     */
    private void loadChunks(){
        int chunkSize = (int) windowDimensions.x()/2;
//        int chunkSize = 100;
        int newChunk = (int) Math.floor(avatar.transform().getCenter().x() / chunkSize);

//        System.out.println("Loading chunks: " + newChunk);
        if (newChunk == chunk){return;}
        if (newChunk > chunk){
            // moving right
            removeChunk(leftChunk);
            leftChunk = currentChunk;
            currentChunk = rightChunk;
            rightChunk = worldElementsInRange((newChunk+1) * chunkSize, (newChunk+2) * chunkSize);
            addChunk(rightChunk);
        }
        else{
            // moving left
            removeChunk(rightChunk);
            rightChunk = currentChunk;
            currentChunk = leftChunk;
            leftChunk = worldElementsInRange((newChunk-1) * chunkSize, (newChunk) * chunkSize);
            addChunk(leftChunk);
        }

        chunk = newChunk;
    }

    /**
     * adds chunk's objects to the game objects collection, each object to its matching layers, with the
     * default value Layer.DEFAULT
     * @param chunk a list of game objects in a chunk of the scene
     */
    private void addChunk(List<GameObject> chunk) {
        for (GameObject object : chunk) {
            int layer = getLayer(object.getTag());
            gameObjects().addGameObject(object, layer);
        }
    }

    /**
     * removes all game objects in chunk from scene.
     * @param chunk a List of game objects, all in a chunk of the scene.
     */
    private void removeChunk(List<GameObject> chunk) {
        for (GameObject object : chunk) {
            int layer = getLayer(object.getTag());
            gameObjects().removeGameObject(object, layer);
        }
    }

    /**
     * uses the tag to match a Game Object layer. default value for an unsupported tag is Layer.DEFAULT
     * supports: top ground, underground, trunk, leaf, fruit
     * @param tag the tag value of a game object. can be accessed with object.getTag()
     * @return Layer that the object holding the tag belongs to.
     */
    private static int getLayer(String tag) {
        return switch (tag) {
            case Terrain.TOP_GROUND_TAG -> TOP_GROUND_LAYER;
            case Terrain.UNDER_GROUND_TAG -> UNDER_GROUND_LAYER;
            case Flora.TRUNK_TAG, Flora.FRUIT_TAG -> Layer.STATIC_OBJECTS;
            case Flora.LEAF_TAG -> Layer.BACKGROUND;
            default -> Layer.DEFAULT;
        };
    }

    /**
     * builds a list of all the world elements that live in the given range of x value. these elements are
     * terrain blocks and flora blocks and fruit.
     * Note: Flora objects (leaves, trunk blocks and fruit) are all included when the x value of the trunk
     * is in the given range
     * @param minX the start of the range of x values, in pixels
     * @param maxX the end of the range of x values, in pixels
     * @return A List object holding the game objects that belong to the given range.
     */
    private List<GameObject> worldElementsInRange(float minX, float maxX){
        List<GameObject> objects = new ArrayList<>();
        objects.addAll(terrain.createInRange(minX, maxX));
        objects.addAll(flora.createInRange(minX, maxX));

        return objects;
    }

    /**
     * Called on every frame of the game
     * @param deltaTime The time, in seconds, that passed since the last invocation
     *                  of this method (i.e., since the last frame). This is useful
     *                  for either accumulating the total time that passed since some
     *                  event, or for physics integration (i.e., multiply this by
     *                  the acceleration to get an estimate of the added velocity or
     *                  by the velocity to get an estimate of the difference in position).
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        loadChunks();
    }

    /**
     * The main function calling the game manager to run. takes no CL arguments
     * @param args an array of argument.
     */
    public static void main(String[] args) {
        new PepseGameManager("Pepse", new Vector2(1200  , 800)).run();
    }
}
