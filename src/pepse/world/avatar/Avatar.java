package pepse.world.avatar;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.ImageReader;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.AnimationRenderable;
import danogl.util.Vector2;
import pepse.world.Terrain;
import pepse.world.trees.Flora;

import java.awt.event.KeyEvent;
import java.util.function.Consumer;

/**
 * The game object for the avatar. the avatar moves with the arrow keys and jumps with the space key.
 * moving and jumping costs energy, which regenerates while standing idle. energy can also be replenished
 * using the addEnergy() method.
 */
public class Avatar extends GameObject {
    private static final Vector2 DIMENSIONS = new Vector2(50, 78);

    // physics values:
    private static final float GRAVITY = 600;
    private static final float VELOCITY_X = 400;
    private static final float VELOCITY_Y = -600;

    // energy constants:
    private static final int MOVE_COST = 2;
    private static final int JUMP_COST = 20;
    private static final int DOUBLE_JUMP_COST = 50;
    private static final int MAX_ENERGY = 100;
    private static final int MIN_ENERGY = 0;

    // animation frame names:
    private static final String IDLE_ANIMATION = "idle";
    private static final String JUMP_ANIMATION = "jump";
    private static final String RUN_ANIMATION = "run";

    // animation frame counts:
    private static final int NUM_IDLE_FRAMES = 4;
    private static final int NUM_JUMP_FRAMES = 4;
    private static final int NUM_RUN_FRAMES = 6;

    // general animation data:
    private static final double TIME_BETWEEN_ANIMATION_CLIPS = 0.2;
    private static final String ASSETS_PATH_FORMAT = "assets/%s_%d.png";

    // animation frame dimension data:
    private static final Vector2 IDLE_DIMENSIONS = new Vector2(50, 78);
    private static final Vector2 JUMP_DIMENSIONS = new Vector2(69, 73);
    private static final Vector2 RUN_DIMENSIONS = new Vector2(58, 73);

/*
    // public avatar tag
    public static final String AVATAR_TAG = "avatar";
*/

    // private fields
    private final UserInputListener inputListener;
    private final AnimationRenderable idleAnimation;
    private final AnimationRenderable jumpAnimation;
    private final AnimationRenderable runAnimation;
    private final Consumer<Integer> updateEnergyDisplay;
    private int energy;
    private MovementState currentState;

    /**
     * Constructs a new Avatar instance. the Avatar can move with the arrow and space keys. has an energy
     * system that is used up when moving and is replenished when idle.
     * @param topLeftCorner the top left corner for the avatar's sprite to start at
     * @param inputListener InputListener object that is used to detect movement keys
     * @param imageReader ImageReader object that is used to read sprite images.
     * @param updateEnergyDisplay Callback to update the display of the avatar's current energy. will be
     *                            called on avery change in energy.
     */
    public Avatar(Vector2 topLeftCorner, UserInputListener inputListener, ImageReader imageReader,
                  Consumer<Integer> updateEnergyDisplay) {
        super(topLeftCorner, DIMENSIONS,
                null);
        this.updateEnergyDisplay = updateEnergyDisplay;

        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        transform().setAccelerationY(GRAVITY);
        this.inputListener = inputListener;
        this.energy = MAX_ENERGY;

        // initializing the animations
        this.idleAnimation = new AnimationRenderable(
                generateSpritePaths(IDLE_ANIMATION, NUM_IDLE_FRAMES), imageReader, true,
                TIME_BETWEEN_ANIMATION_CLIPS);
        this.jumpAnimation = new AnimationRenderable(
                generateSpritePaths(JUMP_ANIMATION, NUM_JUMP_FRAMES), imageReader, true,
                TIME_BETWEEN_ANIMATION_CLIPS);
        this.runAnimation = new AnimationRenderable(
                generateSpritePaths(RUN_ANIMATION, NUM_RUN_FRAMES), imageReader, true,
                TIME_BETWEEN_ANIMATION_CLIPS);

        updateEnergyDisplay.accept(energy);

        setState(new IdleState());

//        setTag(AVATAR_TAG);

    }

    /**
     * called once per game update
     * @param deltaTime The time elapsed, in seconds, since the last frame. Can
     *                  be used to determine a new position/velocity by multiplying
     *                  this delta with the velocity/acceleration respectively
     *                  and adding to the position/velocity:
     *                  velocity += deltaTime*acceleration
     *                  pos += deltaTime*velocity
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        handleMovement();
    }

    /**
     * Helper function that is used to generate the file paths to different animation sprites with the same
     * prefix and different numerators.
     * @param prefix the prefix of the sprite image. e.g. "run", "idle", etc.
     * @param amount the amount of images with the same prefix
     * @return an array of paths to the files.
     */
    private String[] generateSpritePaths(String prefix, int amount){
        String[] paths = new String[amount];

        for (int i=0; i<amount; i++){
            paths[i] = String.format(ASSETS_PATH_FORMAT, prefix, i);
        }

        return paths;
    }

    /**
     * handles the movement of the avatar, taking input from pressed keys and altering the energy of the
     * character accordingly
     */
    private void handleMovement() {
        currentState.handleMovement();
        // handle horizontal flipping of the avatar
        if (getVelocity().x() > 0){
            renderer().setIsFlippedHorizontally(false);
        }
        if (getVelocity().x() < 0){
            renderer().setIsFlippedHorizontally(true);
        }
    }

    /**
     * Updates the current energy, updating the energy display callback. if the new energy out of range it
     * does nothing.
     * @param newEnergy the new energy value
     */
    private void updateEnergy(int newEnergy) {
        energy = (newEnergy > MAX_ENERGY || newEnergy < MIN_ENERGY)? energy : newEnergy;
        updateEnergyDisplay.accept(newEnergy);
    }

    /**
     * @return false if the avatar is in the air, true if it's standing on the ground
     */
    private boolean isGrounded(){
        return !(Math.abs(getVelocity().y()) > 0.001f);
    }

    /**
     * Setter for the current movement state of the avatar. sets the state and calls its enter method
     * @param newState the new MovementState to be set as the current one
     */
    private void setState(MovementState newState){
        currentState = newState;
        currentState.enterState();
    }

    /**
     * Adds the energy to the current amount. the avatars energy caps out at 100. updating this also
     * updates the display.
     * @param energy the amount of energy to add
     */
    public void addEnergy(float energy){
        updateEnergy(this.energy+ (int)energy);
    }

    /**
     * Called upon collision with another object
     * @param other The GameObject with which a collision occurred.
     * @param collision Information regarding this collision.
     *                  A reasonable elastic behavior can be achieved with:
     *                  setVelocity(getVelocity().flipped(collision.getNormal()));
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);

        if (other.getTag().equals(Terrain.TOP_GROUND_TAG) || other.getTag().equals(Flora.TRUNK_TAG)
                && collision.getNormal().y()>0 && getVelocity().y()>0){
            this.transform().setVelocityY(0);
        }
    }


    // ========== INNER CLASSES =========

    /**
     * State pattern interface for handling the different movement states of the avatar, those being
     * idle, running and jumping.
     */
    public interface MovementState {
        /**
         * Called once upon entering the state
         */
        void enterState();

        /**
         * Called every update, handles the movement of the avatar
         */
        void handleMovement();
    }

    private class IdleState implements MovementState {

        /**
         * Called once upon entering the state, handles changing the rendering of the avatar
         */
        @Override
        public void enterState() {
            renderer().setRenderable(idleAnimation);
            setDimensions(IDLE_DIMENSIONS);
        }

        /**
         * Called on every update, handles the movement of the avatar and changing between states
         */
        @Override
        public void handleMovement() {
            updateEnergy(energy+1);

            if (inputListener.isKeyPressed(KeyEvent.VK_SPACE) && energy >= JUMP_COST){
                setState(new JumpState());
                return;
            }

            if(inputListener.isKeyPressed(KeyEvent.VK_LEFT) ||
                    inputListener.isKeyPressed(KeyEvent.VK_RIGHT)){
                setState(new RunState());
            }
        }
    }

    private class RunState implements MovementState {
        /**
         * Called once upon entering the state, handles changing the rendering of the avatar
         */
        @Override
        public void enterState() {
            renderer().setRenderable(runAnimation);
            setDimensions(RUN_DIMENSIONS);
        }

        /**
         * Called on every update, handles the movement of the avatar and changing between states
         */
        @Override
        public void handleMovement() {

            float xVel = 0;

            if(inputListener.isKeyPressed(KeyEvent.VK_LEFT) && energy >= MOVE_COST &&
                    !inputListener.isKeyPressed(KeyEvent.VK_RIGHT)){
                // move left
                xVel -= VELOCITY_X;
                if (isGrounded()) {
                    updateEnergy(energy-MOVE_COST);
                }
            }
            if(inputListener.isKeyPressed(KeyEvent.VK_RIGHT) && energy >= MOVE_COST &&
                    !inputListener.isKeyPressed(KeyEvent.VK_LEFT)) {
                // move right
                xVel += VELOCITY_X;
                if (isGrounded()) {
                    updateEnergy(energy - MOVE_COST);
                }
            }
            transform().setVelocityX(xVel);

            if (xVel == 0){
                setState(new IdleState());
            }

            // check if jumping
            if (inputListener.isKeyPressed(KeyEvent.VK_SPACE) && energy >= JUMP_COST){
                setState(new JumpState());
            }
        }
    }

    private class JumpState implements MovementState {

        /**
         * Called once upon entering the state, handles changing the rendering of the avatar and the
         * initial cost of jumping
         */
        @Override
        public void enterState() {
            renderer().setRenderable(jumpAnimation);
            setDimensions(JUMP_DIMENSIONS);
            updateEnergy(energy-JUMP_COST);
            transform().setVelocityY(VELOCITY_Y);
        }

        /**
         * Called on every update, handles the movement of the avatar and changing between states
         */
        @Override
        public void handleMovement() {

            float xVel = 0;

            if(inputListener.isKeyPressed(KeyEvent.VK_LEFT)){
                // move left
                xVel -= VELOCITY_X;
            }
            if(inputListener.isKeyPressed(KeyEvent.VK_RIGHT)) {
                // move right
                xVel += VELOCITY_X;
            }
            transform().setVelocityX(xVel);

            if (isGrounded()){
                setState(new IdleState());
            }

            // check if double jumping
            if (inputListener.isKeyPressed(KeyEvent.VK_SPACE)
                    && getVelocity().y() > 0 && energy >= DOUBLE_JUMP_COST){
                transform().setVelocityY(VELOCITY_Y);
                updateEnergy(energy-DOUBLE_JUMP_COST);
            }
        }
    }
}
