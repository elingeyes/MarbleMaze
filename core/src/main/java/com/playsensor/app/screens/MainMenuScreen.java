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

public class MainMenuScreen implements Screen {

    private final PlaySensorGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final BitmapFont font;
    private final BitmapFont titleFont;
    private final GlyphLayout glyphLayout;
    private final ShapeRenderer shapeRenderer;

    private final Rectangle btnPlay;
    private final Rectangle btnLevels;
    private final Rectangle btnSettings;
    private final Rectangle btnExit;

    private final Vector3 touchPoint;

    public MainMenuScreen(PlaySensorGame game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(666, 375, camera);
        this.font = new BitmapFont();
        this.font.getData().setScale(1.6f);

        this.titleFont = new BitmapFont();
        this.titleFont.getData().setScale(2.5f);

        this.glyphLayout = new GlyphLayout();
        this.shapeRenderer = new ShapeRenderer();
        this.touchPoint = new Vector3();

        float btnW = 260;
        float btnH = 45;
        float btnX = (666 - btnW) / 2.0f;

        btnPlay = new Rectangle(btnX, 220, btnW, btnH);
        btnLevels = new Rectangle(btnX, 165, btnW, btnH);
        btnSettings = new Rectangle(btnX, 110, btnW, btnH);
        btnExit = new Rectangle(btnX, 55, btnW, btnH);
    }

    @Override
    public void show() {
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.18f, 0.12f, 0.08f, 1f);

        camera.update();
        game.getBatch().setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        if (Gdx.input.justTouched()) {
            viewport.unproject(touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0));

            if (btnPlay.contains(touchPoint.x, touchPoint.y)) {
                game.getSoundManager().playClickSound();
                game.setScreen(new GameScreen(game, 1));
                return;
            } else if (btnLevels.contains(touchPoint.x, touchPoint.y)) {
                game.getSoundManager().playClickSound();
                game.setScreen(new LevelSelectScreen(game));
                return;
            } else if (btnSettings.contains(touchPoint.x, touchPoint.y)) {
                game.getSoundManager().playClickSound();
                game.setScreen(new SettingsScreen(game));
                return;
            } else if (btnExit.contains(touchPoint.x, touchPoint.y)) {
                game.getSoundManager().playClickSound();
                Gdx.app.exit();
            }
        }

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(0.35f, 0.22f, 0.14f, 1f);
        shapeRenderer.rect(130, 285, 406, 65);

        drawButtonBg(btnPlay, touchPoint);
        drawButtonBg(btnLevels, touchPoint);
        drawButtonBg(btnSettings, touchPoint);
        drawButtonBg(btnExit, touchPoint);

        shapeRenderer.end();

        game.getBatch().begin();

        titleFont.setColor(Color.GOLD);
        glyphLayout.setText(titleFont, "MARBLE MAZE");
        titleFont.draw(game.getBatch(), "MARBLE MAZE", (666 - glyphLayout.width) / 2.0f, 332);

        drawButtonLabel("JUGAR", btnPlay);
        drawButtonLabel("SELECCIONAR NIVEL", btnLevels);
        drawButtonLabel("CONFIGURACIÓN", btnSettings);
        drawButtonLabel("SALIR", btnExit);

        game.getBatch().end();
    }

    private void drawButtonBg(Rectangle rect, Vector3 touch) {
        boolean hover = rect.contains(touch.x, touch.y);
        if (hover) {
            shapeRenderer.setColor(0.60f, 0.40f, 0.20f, 1f);
        } else {
            shapeRenderer.setColor(0.42f, 0.27f, 0.15f, 1f);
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
