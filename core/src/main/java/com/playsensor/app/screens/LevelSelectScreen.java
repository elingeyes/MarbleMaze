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

public class LevelSelectScreen implements Screen {

    private final PlaySensorGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;

    private final BitmapFont font;
    private final BitmapFont titleFont;
    private final BitmapFont cardFont;
    private final GlyphLayout glyphLayout;
    private final ShapeRenderer shapeRenderer;

    private final Rectangle[] levelCards;
    private final Rectangle btnBack;
    private final Vector3 touchPoint;

    private int unlockedLevel;

    public LevelSelectScreen(PlaySensorGame game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(666, 375, camera);

        this.font = new BitmapFont();
        this.font.getData().setScale(1.2f);

        this.titleFont = new BitmapFont();
        this.titleFont.getData().setScale(2.2f);

        this.cardFont = new BitmapFont();
        this.cardFont.getData().setScale(1.5f);

        this.glyphLayout = new GlyphLayout();
        this.shapeRenderer = new ShapeRenderer();
        this.touchPoint = new Vector3();

        this.levelCards = new Rectangle[5];

        float cardW = 145;
        float cardH = 90;

        levelCards[0] = new Rectangle(65, 200, cardW, cardH);
        levelCards[1] = new Rectangle(260, 200, cardW, cardH);
        levelCards[2] = new Rectangle(455, 200, cardW, cardH);

        levelCards[3] = new Rectangle(162, 90, cardW, cardH);
        levelCards[4] = new Rectangle(357, 90, cardW, cardH);

        btnBack = new Rectangle(213, 22, 240, 42);
    }

    @Override
    public void show() {
        unlockedLevel = game.getPreferencesManager().getUnlockedLevel();
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.18f, 0.12f, 0.08f, 1f);

        camera.update();
        game.getBatch().setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        if (Gdx.input.justTouched()) {
            viewport.unproject(touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0));

            for (int i = 0; i < 5; i++) {
                int levelNum = i + 1;
                if (levelCards[i].contains(touchPoint.x, touchPoint.y)) {
                    game.getSoundManager().playClickSound();
                    if (levelNum <= unlockedLevel) {
                        game.setScreen(new GameScreen(game, levelNum));
                        return;
                    }
                }
            }

            if (btnBack.contains(touchPoint.x, touchPoint.y)) {
                game.getSoundManager().playClickSound();
                game.setScreen(new MainMenuScreen(game));
                return;
            }
        }

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (int i = 0; i < 5; i++) {
            int levelNum = i + 1;
            boolean isUnlocked = levelNum <= unlockedLevel;
            boolean hover = levelCards[i].contains(touchPoint.x, touchPoint.y);

            if (isUnlocked) {
                if (hover) {
                    shapeRenderer.setColor(0.55f, 0.38f, 0.20f, 1f);
                } else {
                    shapeRenderer.setColor(0.40f, 0.26f, 0.14f, 1f);
                }
            } else {
                shapeRenderer.setColor(0.22f, 0.16f, 0.12f, 1f);
            }

            shapeRenderer.rect(levelCards[i].x, levelCards[i].y, levelCards[i].width, levelCards[i].height);
        }

        drawButtonBg(btnBack);

        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        Gdx.gl.glLineWidth(2.0f);
        for (int i = 0; i < 5; i++) {
            int levelNum = i + 1;
            if (levelNum <= unlockedLevel) {
                shapeRenderer.setColor(Color.GOLD);
            } else {
                shapeRenderer.setColor(Color.GRAY);
            }
            shapeRenderer.rect(levelCards[i].x, levelCards[i].y, levelCards[i].width, levelCards[i].height);
        }
        shapeRenderer.end();

        game.getBatch().begin();

        titleFont.setColor(Color.GOLD);
        glyphLayout.setText(titleFont, "SELECCIONAR NIVEL");
        titleFont.draw(game.getBatch(), "SELECCIONAR NIVEL", (666 - glyphLayout.width) / 2.0f, 335);

        for (int i = 0; i < 5; i++) {
            int levelNum = i + 1;
            boolean isUnlocked = levelNum <= unlockedLevel;
            Rectangle rect = levelCards[i];

            if (isUnlocked) {
                cardFont.setColor(Color.GOLD);
                String lvlText = "NIVEL " + levelNum;
                glyphLayout.setText(cardFont, lvlText);
                cardFont.draw(game.getBatch(), lvlText, rect.x + (rect.width - glyphLayout.width) / 2.0f, rect.y + rect.height - 18);

                font.setColor(Color.GREEN);
                glyphLayout.setText(font, "DISPONIBLE");
                font.draw(game.getBatch(), "DISPONIBLE", rect.x + (rect.width - glyphLayout.width) / 2.0f, rect.y + 30);
            } else {
                cardFont.setColor(Color.GRAY);
                String lvlText = "NIVEL " + levelNum;
                glyphLayout.setText(cardFont, lvlText);
                cardFont.draw(game.getBatch(), lvlText, rect.x + (rect.width - glyphLayout.width) / 2.0f, rect.y + rect.height - 18);

                font.setColor(Color.RED);
                glyphLayout.setText(font, "[ BLOQUEADO ]");
                font.draw(game.getBatch(), "[ BLOQUEADO ]", rect.x + (rect.width - glyphLayout.width) / 2.0f, rect.y + 30);
            }
        }

        font.setColor(Color.WHITE);
        glyphLayout.setText(font, "VOLVER AL MENÚ");
        font.draw(game.getBatch(), "VOLVER AL MENÚ", btnBack.x + (btnBack.width - glyphLayout.width) / 2.0f, btnBack.y + (btnBack.height + glyphLayout.height) / 2.0f);

        game.getBatch().end();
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
        cardFont.dispose();
        shapeRenderer.dispose();
    }
}
