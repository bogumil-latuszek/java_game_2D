package io.github.JavaGame2D;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.JavaGame2D.Dialogue.DialogueUI;
import io.github.JavaGame2D.Enums.GameMode;
import io.github.JavaGame2D.Systems.*;
import io.github.JavaGame2D.UserInterface.GameHUD;
import com.badlogic.gdx.Input;

public class PlayScreen implements Screen {

    private final GameManager gameManager;
    //private Stage inGameHUD; // handles and draws Hp bar, mini-menu, etc.
    private GameHUD inGameHUD;
    private Stage gameOverlay; // handles and draws menu, dialogue, inventory, etc.
    private boolean isPaused = false;

    // shared systems
    private RenderingSystem renderingSystem;
    private PhysicsSystem physicsSystem;
    private GameSettings gameSettings;
    private LevelManager levelManager;
    private EntityComponentManager ecm;
    private FileSystem fileSystem;
    private OrthographicCamera camera;
    private Vector2 screenSizeInGameUnits;
    private TextureManager textureManager;

    // play-only systems
    private PlayerInterface playerInterface;
    private PlayerInputSystem playerInputSystem;
    private PlayerCharacterController playerCharacterController;
    private AnimationSystem animationSystem;
    private DamageSystem damageSystem;
    private PlayerDeathHandler playerDeathHandler;
    private TeleporterSystem teleporterSystem;
    private PlayerCameraController cameraController;
    private DialogueUI dialogueUI;
    private InteractionManager interactionManager;
    private DialogueSystem dialogueSystem;


    public PlayScreen(GameManager gameManager){
        this.gameManager = gameManager;

        // get shared systems
        renderingSystem = gameManager.renderingSystem;
        physicsSystem = gameManager.physicsSystem;
        gameSettings = gameManager.gameSettings;
        levelManager = gameManager.levelManager;
        ecm = gameManager.ecm;
        fileSystem = gameManager.fileSystem;
        camera = gameManager.camera;
        screenSizeInGameUnits = gameManager.screenSizeInGameUnits;
        textureManager = gameManager.textureManager;


        // create HUD stage
        // ... add your health bar, score labels ...
        Skin uiskin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        inGameHUD = new GameHUD(uiskin);// TODO: remove?

        // create overlay stage
        gameOverlay = new Stage(new ScreenViewport());
        // ... add your menu, inventory, dialogue...

        // Instantiate play-only systems
        playerInterface = new PlayerInterface();
        dialogueUI = new DialogueUI(gameOverlay, camera, uiskin);
        dialogueSystem = new DialogueSystem(ecm, fileSystem, dialogueUI);
        interactionManager = new InteractionManager(dialogueSystem);
        playerCharacterController = new PlayerCharacterController(ecm, interactionManager);
        animationSystem = new AnimationSystem(ecm, fileSystem, playerCharacterController, textureManager);
        playerInputSystem = new PlayerInputSystem();
        damageSystem = new DamageSystem(ecm);
        playerDeathHandler = new PlayerDeathHandler();
        teleporterSystem = new TeleporterSystem(ecm);
        cameraController = new PlayerCameraController(camera, screenSizeInGameUnits.x, screenSizeInGameUnits.y, ecm);

        // Update newly created player-oriented systems about existing player character's ID and Health
        levelManager.triggerPlayerDataUpdate();
    }

    @Override
    public void show() {
        // Set input processor (UI first, then game controls)
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(gameOverlay);
        multiplexer.addProcessor(inGameHUD.getStage());
        //multiplexer.addProcessor(gameInputProcessor);// since game doesn't eat the same input as overlay/hud this isn't important FOR NOW
        Gdx.input.setInputProcessor(multiplexer);
    }

    // this function may be called "render"
    // but this is actually one frame of our main loop
    @Override
    public void render(float delta) {

        // --- SWITCH TO EDIT MODE ---
        if (Gdx.input.isKeyJustPressed(Input.Keys.F4)) {
            gameManager.switchToDifferentGameMode(GameMode.LEVEL_EDIT);
            return; // Stop processing this frame (screen will be replaced)
        }

        if (!isPaused){
            // update Game World
            playerInputSystem.update();
            playerCharacterController.update(delta);
            playerInterface.update(delta);

            damageSystem.update(delta);
            physicsSystem.update(delta);
            animationSystem.update(delta);
            cameraController.update();
            dialogueSystem.update();

            playerDeathHandler.update(delta);
        }
        // Render Game World
        renderingSystem.renderGameWorld();
        playerInterface.render();

        // Render HUD
        inGameHUD.update(delta);
        inGameHUD.render();
        dialogueUI.update(delta);

        // render overlay
        gameOverlay.act(delta);
        gameOverlay.draw();

        gameManager.runtimeDataOverlay.update(delta);
        gameManager.runtimeDataOverlay.render();

        // Load new level if changed
        levelManager.loadLevelIfChanged();
    }

    @Override
    public void resize(int width, int height) {
        inGameHUD.resizeViewport(width, height, true);
        gameOverlay.getViewport().update(width, height, true);
        cameraController.resizeViewport(width, height);
        gameManager.runtimeDataOverlay.resizeViewport(width, height, true);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {
        // CRITICAL: Remove play-only systems so they don't run in EditMode
        //engine.removeSystem(playerControl);
        //engine.removeSystem(enemyAI);
        Gdx.input.setInputProcessor(null); // prevent input leaks
    }

    @Override
    public void dispose() {
        //TODO: check why this is done
        inGameHUD.dispose();
        gameOverlay.dispose();

        renderingSystem.dispose();
        playerInterface.dispose();
    }
}
