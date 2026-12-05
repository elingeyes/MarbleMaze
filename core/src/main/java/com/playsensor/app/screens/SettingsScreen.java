package com.playsensor.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.playsensor.app.PlaySensorGame;
import com.playsensor.app.physics.AccelerometerController;
import com.playsensor.app.utils.PreferencesManager;

import java.util.Locale;

public class SettingsScreen implements Screen {

    private final PlaySensorGame game;
    private final PreferencesManager prefs;
    private final AccelerometerController sensorController;

    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final BitmapFont font;
    private final BitmapFont titleFont;
    private final GlyphLayout glyphLayout;
    private final ShapeRenderer shapeRenderer;

    private final Rectangle btnSensMinus;
    private final Rectangle btnSensPlus;
    private final Rectangle btnToggleMusic;
    private final Rectangle btnToggleSound;
    private final Rectangle btnRecalibrate;
    private final Rectangle btnBack;

    private final Vector3 touchPoint;

    private float sensitivity;
    private boolean musicEnabled;
    private boolean soundEnabled;

    private String calibStatusMsg = "";
    private float calibMsgTimer = 0f;

    public SettingsScreen(PlaySensorGame game) {
        this.game = game;
        this.prefs = game.getPreferencesManager();
        this.sensorController = new AccelerometerController(prefs);

        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(666, 375, camera);

        this.font = new BitmapFont();
        this.font.getData().setScale(1.2f);

        this.titleFont = new BitmapFont();
        this.titleFont.getData().setScale(2.2f);

        this.glyphLayout = new GlyphLayout();
        this.shapeRenderer = new ShapeRenderer();
        this.touchPoint = new Vector3();

        this.sensitivity = prefs.getSensitivity();
        this.musicEnabled = prefs.isMusicEnabled();
        this.soundEnabled = prefs.isSoundEnabled();

        // Control positions
        float rowX = 140;

        // Sensitivity [-] [+]
        btnSensMinus = new Rectangle(rowX + 220, 240, 45, 36);
        btnSensPlus = new Rectangle(rowX + 325, 240, 45, 36);

        // Music Toggle
        btnToggleMusic = new Rectangle(rowX + 220, 185, 150, 36);

        // Sound Toggle
        btnToggleSound = new Rectangle(rowX + 220, 130, 150, 36);

        // Recalibrate Button
        btnRecalibrate = new Rectangle(rowX + 80, 75, 226, 38);

        // Back Button
        btnBack = new Rectangle((666 - 220) / 2.0f, 20, 220, 40);
    }

    @Override
    public void show() {
        sensitivity = prefs.getSensitivity();
        musicEnabled = prefs.isMusicEnabled();
        soundEnabled = prefs.isSoundEnabled();
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.18f, 0.12f, 0.08f, 1f);

        if (calibMsgTimer > 0) {
            calibMsgTimer -= delta;
            if (calibMsgTimer <= 0) {
                calibStatusMsg = "";
            }
        }

        camera.update();
        game.getBatch().setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        // Input Handling
        if (Gdx.input.justTouched()) {
            camera.unproject(touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0));

            // Sensitivity -
            if (btnSensMinus.contains(touchPoint.x, touchPoint.y)) {
                sensitivity = Math.max(0.5f, sensitivity - 0.25f);
                prefs.setSensitivity(sensitivity);
            }
            // Sensitivity +
            else if (btnSensPlus.contains(touchPoint.x, touchPoint.y)) {
                sensitivity = Math.min(2.5f, sensitivity + 0.25f);
                prefs.setSensitivity(sensitivity);
            }
            // Music Toggle
            else if (btnToggleMusic.contains(touchPoint.x, touchPoint.y)) {
                musicEnabled = !musicEnabled;
                prefs.setMusicEnabled(musicEnabled);
            }
            // Sound Toggle
            else if (btnToggleSound.contains(touchPoint.x, touchPoint.y)) {
                soundEnabled = !soundEnabled;
                prefs.setSoundEnabled(soundEnabled);
            }
            // Recalibrate
            else if (btnRecalibrate.contains(touchPoint.x, touchPoint.y)) {
                if (sensorController.isAccelerometerAvailable()) {
                    sensorController.calibrateCurrentPosition();
                    calibStatusMsg = "¡Sensor Recalibrado con Éxito!";
                } else {
                    calibStatusMsg = "Acelerómetro No Disponible (Modo Táctil/Teclado)";
                }
                calibMsgTimer = 2.5f;
            }
            // Back Button
            else if (btnBack.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(new MainMenuScreen(game));
                return;
            }
        }

        // Draw Background Box & Control Buttons
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(0.32f, 0.20f, 0.12f, 1f);
        shapeRenderer.rect(100, 15, 466, 345);

        // Sensitivity buttons
        drawButtonBg(btnSensMinus);
        drawButtonBg(btnSensPlus);

        // Music & Sound toggles
        drawToggleBg(btnToggleMusic, musicEnabled);
        drawToggleBg(btnToggleSound, soundEnabled);

        // Recalibrate button
        drawButtonBg(btnRecalibrate);

        // Back button
        drawButtonBg(btnBack);

        shapeRenderer.end();

        // Draw Text Labels
        game.getBatch().begin();

        titleFont.setColor(Color.GOLD);
        glyphLayout.setText(titleFont, "CONFIGURACIÓN");
        titleFont.draw(game.getBatch(), "CONFIGURACIÓN", (666 - glyphLayout.width) / 2.0f, 335);

        font.setColor(Color.WHITE);

        // Row 1: Sensitivity
        font.draw(game.getBatch(), "Sensibilidad del Sensor:", 120, 264);
        font.setColor(Color.GOLD);
        String sensStr = String.format(Locale.US, "%.2fx", sensitivity);
        font.draw(game.getBatch(), sensStr, 385, 264);

        font.setColor(Color.WHITE);
        drawButtonLabel("-", btnSensMinus);
        drawButtonLabel("+", btnSensPlus);

        // Row 2: Music
        font.draw(game.getBatch(), "Música de Fondo:", 120, 209);
        drawButtonLabel(musicEnabled ? "ACTIVADA" : "DESACTIVADA", btnToggleMusic);

        // Row 3: Sound Effects
        font.draw(game.getBatch(), "Efectos de Sonido:", 120, 154);
        drawButtonLabel(soundEnabled ? "ACTIVADOS" : "DESACTIVADOS", btnToggleSound);

        // Row 4: Recalibrate
        drawButtonLabel("RECALIBRAR SENSOR", btnRecalibrate);

        // Feedback message
        if (!calibStatusMsg.isEmpty()) {
            font.setColor(sensorController.isAccelerometerAvailable() ? Color.GREEN : Color.YELLOW);
            glyphLayout.setText(font, calibStatusMsg);
            font.draw(game.getBatch(), calibStatusMsg, (666 - glyphLayout.width) / 2.0f, 122);
        }

        // Back button
        drawButtonLabel("VOLVER AL MENÚ", btnBack);

        game.getBatch().end();
    }

    private void drawButtonBg(Rectangle rect) {
        boolean hover = rect.contains(touchPoint.x, touchPoint.y);
        if (hover) {
            shapeRenderer.setColor(0.55f, 0.35f, 0.18f, 1f);
        } else {
            shapeRenderer.setColor(0.40f, 0.27f, 0.14f, 1f);
        }
        shapeRenderer.rect(rect.x, rect.y, rect.width, rect.height);
    }

    private void drawToggleBg(Rectangle rect, boolean enabled) {
        boolean hover = rect.contains(touchPoint.x, touchPoint.y);
        if (enabled) {
            if (hover) {
                shapeRenderer.setColor(0.20f, 0.55f, 0.20f, 1f);
            } else {
                shapeRenderer.setColor(0.15f, 0.42f, 0.15f, 1f);
            }
        } else {
            if (hover) {
                shapeRenderer.setColor(0.55f, 0.20f, 0.20f, 1f);
            } else {
                shapeRenderer.setColor(0.42f, 0.15f, 0.15f, 1f);
            }
        }
        shapeRenderer.rect(rect.x, rect.y, rect.width, rect.height);
    }

    private void drawButtonLabel(String text, Rectangle rect) {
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
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        font.dispose();
        titleFont.dispose();
        shapeRenderer.dispose();
    }
}
