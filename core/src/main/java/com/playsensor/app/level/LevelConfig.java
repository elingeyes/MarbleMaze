package com.playsensor.app.level;

import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.List;

public class LevelConfig {
    private final int levelNumber;
    private final String boardTexturePath;
    private final float ballStartX;
    private final float ballStartY;
    private final List<Rectangle> walls;
    private final List<Circle> hazardHoles;
    private Circle goalHole;

    public LevelConfig(int levelNumber, String boardTexturePath, float ballStartX, float ballStartY) {
        this.levelNumber = levelNumber;
        this.boardTexturePath = boardTexturePath;
        this.ballStartX = ballStartX;
        this.ballStartY = ballStartY;
        this.walls = new ArrayList<>();
        this.hazardHoles = new ArrayList<>();
    }

    public void addWall(float x, float y, float width, float height) {
        walls.add(new Rectangle(x, y, width, height));
    }

    public void addHazardHole(float x, float y, float radius) {
        hazardHoles.add(new Circle(x, y, radius));
    }

    public void setGoalHole(float x, float y, float radius) {
        this.goalHole = new Circle(x, y, radius);
    }

    public int getLevelNumber() {
        return levelNumber;
    }

    public String getBoardTexturePath() {
        return boardTexturePath;
    }

    public float getBallStartX() {
        return ballStartX;
    }

    public float getBallStartY() {
        return ballStartY;
    }

    public List<Rectangle> getWalls() {
        return walls;
    }

    public List<Circle> getHazardHoles() {
        return hazardHoles;
    }

    public Circle getGoalHole() {
        return goalHole;
    }
}
