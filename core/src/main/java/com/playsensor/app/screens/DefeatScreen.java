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

public class DefeatScreen implements Screen {

    private final PlaySensorGame game;
    private final int levelNumber;

    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final BitmapFont font;
    private final BitmapFont titleFont;
    private final GlyphLayout glyphLayout;
    private final ShapeRenderer shapeRenderer;

    private final Rectangle btnRetry;
    private final Rectangle btnLevels;
    private final Rectangle btnMainMenu;

    private final Vector3 touchPoint;

    public DefeatScreen(PlaySensorGame game, int levelNumber) {
        this.game = game;
        this.levelNumber = levelNumber;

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
        float btnH = 40;
        float btnX = (666 - btnW) / 2.0f;

        btnRetry = new Rectangle(btnX, 160, btnW, btnH);
        btnLevels = new Rectangle(btnX, 110, btnW, btnH);
        btnMainMenu = new Rectangle(btnX, 60, btnW, btnH);
    }

    @Override
    public void show() {
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.20f, 0.08f, 0.08f, 1f);

        camera.update();
        game.getBatch().setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        if (Gdx.input.justTouched()) {
            viewport.unproject(touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0));

            if (btnRetry.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(new GameScreen(game, levelNumber));
                return;
            } else if (btnLevels.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(new LevelSelectScreen(game));
                return;
            } else if (btnMainMenu.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(new MainMenuScreen(game));
                return;
            }
        }

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(0.32f, 0.12f, 0.12f, 1f);
        shapeRenderer.rect(120, 40, 426, 290);

        drawButtonBg(btnRetry);
        drawButtonBg(btnLevels);
        drawButtonBg(btnMainMenu);

        shapeRenderer.end();

        game.getBatch().begin();

        titleFont.setColor(Color.CORAL);
        glyphLayout.setText(titleFont, "NIVEL FALLIDO");
        titleFont.draw(game.getBatch(), "NIVEL FALLIDO", (666 - glyphLayout.width) / 2.0f, 305);

        font.setColor(Color.LIGHT_GRAY);
        String msg = "¡La bola ha caído en un agujero!";
        glyphLayout.setText(font, msg);
        font.draw(game.getBatch(), msg, (666 - glyphLayout.width) / 2.0f, 235);

        drawButtonLabel("REINTENTAR", btnRetry);
        drawButtonLabel("SELECCIONAR NIVEL", btnLevels);
        drawButtonLabel("MENÚ PRINCIPAL", btnMainMenu);

        game.getBatch().end();
    }

    private void drawButtonBg(Rectangle rect) {
        boolean hover = rect.contains(touchPoint.x, touchPoint.y);
        if (hover) {
            shapeRenderer.setColor(0.55f, 0.22f, 0.22f, 1f);
        } else {
            shapeRenderer.setColor(0.42f, 0.16f, 0.16f, 1f);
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
