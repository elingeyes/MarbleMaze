package com.playsensor.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.playsensor.app.PlaySensorGame;
import com.playsensor.app.entities.Ball;
import com.playsensor.app.level.LevelConfig;
import com.playsensor.app.level.LevelFactory;
import com.playsensor.app.physics.AccelerometerController;
import com.playsensor.app.physics.CollisionSystem;

public class GameScreen implements Screen {

    private enum State { TUTORIAL, PLAYING, PAUSED, FALLING, WON }

    private final PlaySensorGame game;
    private final int levelNumber;
    private final LevelConfig levelConfig;

    private final OrthographicCamera camera;
    private final Viewport viewport;

    private Texture boardTexture;
    private Texture ballTexture;

    private Ball ball;
    private AccelerometerController sensorController;

    private final BitmapFont font;
    private final BitmapFont titleFont;
    private final GlyphLayout glyphLayout;
    private final ShapeRenderer shapeRenderer;

    private State state = State.PLAYING;
    private float animTimer = 0f;
    private static final float ANIM_DURATION = 0.65f;
    private final Vector2 holeTargetPos = new Vector2();

    private final Rectangle btnPause;
    private final Rectangle btnResume;
    private final Rectangle btnRestart;
    private final Rectangle btnMainMenu;
    private final Rectangle btnTutorialClose;

    private final Vector3 touchPoint;

    public GameScreen(PlaySensorGame game, int levelNumber) {
        this.game = game;
        this.levelNumber = levelNumber;
        this.levelConfig = LevelFactory.getLevel(levelNumber);

        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(666, 375, camera);

        this.font = new BitmapFont();
        this.font.getData().setScale(1.15f);

        this.titleFont = new BitmapFont();
        this.titleFont.getData().setScale(1.8f);

        this.glyphLayout = new GlyphLayout();
        this.shapeRenderer = new ShapeRenderer();
        this.touchPoint = new Vector3();

        // Generous touch hit-box for Pause Button in top-right corner
        this.btnPause = new Rectangle(666 - 80, 375 - 65, 80, 65);

        // Pause menu buttons
        float pBtnW = 220;
        float pBtnH = 40;
        float pBtnX = (666 - pBtnW) / 2.0f;
        this.btnResume = new Rectangle(pBtnX, 210, pBtnW, pBtnH);
        this.btnRestart = new Rectangle(pBtnX, 155, pBtnW, pBtnH);
        this.btnMainMenu = new Rectangle(pBtnX, 100, pBtnW, pBtnH);

        // Tutorial Close Button
        this.btnTutorialClose = new Rectangle((666 - 200) / 2.0f, 55, 200, 40);
    }

    @Override
    public void show() {
        boardTexture = new Texture(levelConfig.getBoardTexturePath());
        ballTexture = new Texture("Canica_de _madera _brillante.png");

        ball = new Ball(levelConfig.getBallStartX(), levelConfig.getBallStartY(), 12.0f);
        sensorController = new AccelerometerController(game.getPreferencesManager());

        if (!game.getPreferencesManager().isTutorialShown()) {
            state = State.TUTORIAL;
        } else {
            state = State.PLAYING;
        }
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.1f, 0.08f, 0.05f, 1f);

        game.getSoundManager().update(delta);

        camera.update();
        game.getBatch().setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        // Tutorial Input Handling
        if (state == State.TUTORIAL) {
            if (Gdx.input.justTouched()) {
                viewport.unproject(touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0));
                if (btnTutorialClose.contains(touchPoint.x, touchPoint.y)) {
                    game.getSoundManager().playClickSound();
                    game.getPreferencesManager().setTutorialShown(true);
                    state = State.PLAYING;
                }
            }
        }
        // Pause & Screen Touch Input Handling
        else if (state == State.PLAYING || state == State.PAUSED) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.BACK)) {
                state = (state == State.PAUSED) ? State.PLAYING : State.PAUSED;
                game.getSoundManager().playClickSound();
            }

            if (Gdx.input.justTouched()) {
                viewport.unproject(touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0));

                if (state == State.PLAYING) {
                    if (btnPause.contains(touchPoint.x, touchPoint.y)) {
                        game.getSoundManager().playClickSound();
                        state = State.PAUSED;
                    }
                } else {
                    if (btnResume.contains(touchPoint.x, touchPoint.y)) {
                        game.getSoundManager().playClickSound();
                        state = State.PLAYING;
                    } else if (btnRestart.contains(touchPoint.x, touchPoint.y)) {
                        game.getSoundManager().playClickSound();
                        ball.reset(levelConfig.getBallStartX(), levelConfig.getBallStartY());
                        state = State.PLAYING;
                    } else if (btnMainMenu.contains(touchPoint.x, touchPoint.y)) {
                        game.getSoundManager().playClickSound();
                        game.setScreen(new MainMenuScreen(game));
                        return;
                    }
                }
            }
        }

        // Gameplay Update Logic
        if (state == State.PLAYING) {
            sensorController.update(delta);

            float sensitivity = game.getPreferencesManager().getSensitivity();
            ball.update(sensorController.getAccelX(), sensorController.getAccelY(), sensitivity, delta);

            // Resolve wall collisions & play collision sound
            CollisionSystem.resolveWallCollisions(ball, levelConfig, game.getSoundManager());

            // Check Hazard Hole Collision
            Circle hazardHole = CollisionSystem.getTriggeredHazardHole(ball, levelConfig);
            if (hazardHole != null) {
                state = State.FALLING;
                animTimer = 0f;
                holeTargetPos.set(hazardHole.x, hazardHole.y);
                ball.getVelocity().set(0, 0);
                game.getSoundManager().playFallSound();
            }

            // Check Goal Hole Collision
            if (CollisionSystem.isBallInGoalHole(ball, levelConfig)) {
                state = State.WON;
                animTimer = 0f;
                Circle goal = levelConfig.getGoalHole();
                if (goal != null) {
                    holeTargetPos.set(goal.x, goal.y);
                } else {
                    holeTargetPos.set(ball.getPosition());
                }
                ball.getVelocity().set(0, 0);
                game.getSoundManager().playVictorySound();
                game.getPreferencesManager().setUnlockedLevel(levelNumber + 1);
            }
        } else if (state == State.FALLING || state == State.WON) {
            animTimer += delta;
            float progress = Math.min(1.0f, animTimer / ANIM_DURATION);

            // Animate ball centering and shrinking into hole
            ball.getPosition().lerp(holeTargetPos, delta * 9.0f);
            ball.setScale(1.0f - progress);

            if (animTimer >= ANIM_DURATION) {
                if (state == State.FALLING) {
                    game.setScreen(new DefeatScreen(game, levelNumber));
                } else {
                    game.setScreen(new VictoryScreen(game, levelNumber));
                }
                return;
            }
        }

        // --- RENDER GAME SCENE ---
        game.getBatch().begin();

        // 1. Render Board Background
        game.getBatch().draw(boardTexture, 0, 0, 666, 375);

        // 2. Render Ball
        ball.render(game.getBatch(), ballTexture);

        // 3. Render HUD Header & Pause Button Label
        font.setColor(Color.WHITE);
        font.draw(game.getBatch(), "Nivel " + levelNumber, 15, 375 - 12);

        game.getBatch().end();

        // Render Pause Button Visual Icon in Top Right
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.35f, 0.22f, 0.12f, 0.85f);
        // Visual button box: X=605, Y=332, W=50, H=35
        shapeRenderer.rect(605, 332, 50, 35);
        shapeRenderer.setColor(Color.WHITE);
        // Pause bars
        shapeRenderer.rect(620, 340, 6, 19);
        shapeRenderer.rect(634, 340, 6, 19);

        // Render Pause Overlay if paused
        if (state == State.PAUSED) {
            Gdx.gl.glEnable(com.badlogic.gdx.graphics.GL20.GL_BLEND);
            shapeRenderer.setColor(0, 0, 0, 0.65f);
            shapeRenderer.rect(0, 0, 666, 375);

            shapeRenderer.setColor(0.28f, 0.18f, 0.10f, 1f);
            shapeRenderer.rect(190, 80, 286, 220);

            drawButtonBg(btnResume);
            drawButtonBg(btnRestart);
            drawButtonBg(btnMainMenu);
        }
        // Render Tutorial Overlay if first time
        else if (state == State.TUTORIAL) {
            Gdx.gl.glEnable(com.badlogic.gdx.graphics.GL20.GL_BLEND);
            shapeRenderer.setColor(0, 0, 0, 0.75f);
            shapeRenderer.rect(0, 0, 666, 375);

            shapeRenderer.setColor(0.30f, 0.18f, 0.10f, 1f);
            shapeRenderer.rect(100, 40, 466, 295);

            drawButtonBg(btnTutorialClose);
        }

        shapeRenderer.end();

        // Render Overlay Texts
        if (state == State.PAUSED) {
            game.getBatch().begin();
            font.setColor(Color.GOLD);
            glyphLayout.setText(font, "JUEGO PAUSADO");
            font.draw(game.getBatch(), "JUEGO PAUSADO", (666 - glyphLayout.width) / 2.0f, 275);

            drawButtonText("CONTINUAR", btnResume);
            drawButtonText("REINICIAR", btnRestart);
            drawButtonText("MENÚ PRINCIPAL", btnMainMenu);
            game.getBatch().end();
        } else if (state == State.TUTORIAL) {
            game.getBatch().begin();

            titleFont.setColor(Color.GOLD);
            glyphLayout.setText(titleFont, "COMO JUGAR");
            titleFont.draw(game.getBatch(), "COMO JUGAR", (666 - glyphLayout.width) / 2.0f, 310);

            font.setColor(Color.WHITE);
            font.draw(game.getBatch(), "1. Inclina el telefono para mover la bola.", 125, 260);
            font.draw(game.getBatch(), "2. Evita caer en los agujeros negros.", 125, 220);
            font.draw(game.getBatch(), "3. Deslizate junto a las paredes de madera.", 125, 180);
            font.draw(game.getBatch(), "4. Llega al agujero final para completar el nivel.", 125, 140);

            drawButtonText("¡ENTENDIDO!", btnTutorialClose);

            game.getBatch().end();
        }
    }

    private void drawButtonBg(Rectangle rect) {
        boolean hover = rect.contains(touchPoint.x, touchPoint.y);
        if (hover) {
            shapeRenderer.setColor(0.55f, 0.35f, 0.18f, 1f);
        } else {
            shapeRenderer.setColor(0.40f, 0.25f, 0.12f, 1f);
        }
        shapeRenderer.rect(rect.x, rect.y, rect.width, rect.height);
    }

    private void drawButtonText(String text, Rectangle rect) {
        font.setColor(Color.WHITE);
        glyphLayout.setText(font, text);
        font.draw(game.getBatch(), text, rect.x + (rect.width - glyphLayout.width) / 2.0f, rect.y + (rect.height + glyphLayout.height) / 2.0f);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {
        if (state == State.PLAYING) {
            state = State.PAUSED;
        }
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        if (boardTexture != null) boardTexture.dispose();
        if (ballTexture != null) ballTexture.dispose();
        font.dispose();
        titleFont.dispose();
        shapeRenderer.dispose();
    }
}
