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

public class VictoryScreen implements Screen {

    private final PlaySensorGame game;
    private final int completedLevel;

    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final BitmapFont font;
    private final BitmapFont titleFont;
    private final GlyphLayout glyphLayout;
    private final ShapeRenderer shapeRenderer;

    private final Rectangle btnNextLevel;
    private final Rectangle btnLevels;
    private final Rectangle btnRetry;
    private final Rectangle btnMainMenu;

    private final Vector3 touchPoint;

    public VictoryScreen(PlaySensorGame game, int completedLevel) {
        this.game = game;
        this.completedLevel = completedLevel;

        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(666, 375, camera);

        this.font = new BitmapFont();
        this.font.getData().setScale(1.2f);

        this.titleFont = new BitmapFont();
        this.titleFont.getData().setScale(2.2f);

        this.glyphLayout = new GlyphLayout();
        this.shapeRenderer = new ShapeRenderer();
        this.touchPoint = new Vector3();

        float btnW = 240;
        float btnH = 38;
        float btnX = (666 - btnW) / 2.0f;

        if (completedLevel < 5) {
            btnNextLevel = new Rectangle(btnX, 195, btnW, btnH);
            btnLevels = new Rectangle(btnX, 150, btnW, btnH);
            btnRetry = new Rectangle(btnX, 105, btnW, btnH);
            btnMainMenu = new Rectangle(btnX, 60, btnW, btnH);
        } else {
            btnNextLevel = null;
            btnLevels = new Rectangle(btnX, 170, btnW, btnH);
            btnRetry = new Rectangle(btnX, 120, btnW, btnH);
            btnMainMenu = new Rectangle(btnX, 70, btnW, btnH);
        }
    }

    @Override
    public void show() {
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.10f, 0.20f, 0.10f, 1f);

        camera.update();
        game.getBatch().setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        if (Gdx.input.justTouched()) {
            viewport.unproject(touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0));

            if (btnNextLevel != null && btnNextLevel.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(new GameScreen(game, completedLevel + 1));
                return;
            } else if (btnLevels.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(new LevelSelectScreen(game));
                return;
            } else if (btnRetry.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(new GameScreen(game, completedLevel));
                return;
            } else if (btnMainMenu.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(new MainMenuScreen(game));
                return;
            }
        }

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.15f, 0.30f, 0.15f, 1f);
        shapeRenderer.rect(120, 40, 426, 300);

        if (btnNextLevel != null) drawButtonBg(btnNextLevel);
        drawButtonBg(btnLevels);
        drawButtonBg(btnRetry);
        drawButtonBg(btnMainMenu);
        shapeRenderer.end();

        game.getBatch().begin();

        titleFont.setColor(Color.GOLD);
        String headerText = (completedLevel == 5) ? "¡JUEGO COMPLETADO!" : "¡NIVEL " + completedLevel + " SUPERADO!";
        glyphLayout.setText(titleFont, headerText);
        titleFont.draw(game.getBatch(), headerText, (666 - glyphLayout.width) / 2.0f, 315);

        font.setColor(Color.LIGHT_GRAY);
        String msg = (completedLevel == 5)
                ? "¡Felicitaciones! Has completado todos los niveles."
                : "¡Gran trabajo! Has llegado a la meta.";
        glyphLayout.setText(font, msg);
        font.draw(game.getBatch(), msg, (666 - glyphLayout.width) / 2.0f, 255);

        if (btnNextLevel != null) drawButtonLabel("SIGUIENTE NIVEL", btnNextLevel);
        drawButtonLabel("SELECCIONAR NIVEL", btnLevels);
        drawButtonLabel("REPETIR NIVEL", btnRetry);
        drawButtonLabel("MENÚ PRINCIPAL", btnMainMenu);

        game.getBatch().end();
    }

    private void drawButtonBg(Rectangle rect) {
        boolean hover = rect.contains(touchPoint.x, touchPoint.y);
        if (hover) {
            shapeRenderer.setColor(0.25f, 0.55f, 0.25f, 1f);
        } else {
            shapeRenderer.setColor(0.18f, 0.40f, 0.18f, 1f);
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
