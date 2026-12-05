package com.playsensor.app.physics;

import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.playsensor.app.audio.SoundManager;
import com.playsensor.app.entities.Ball;
import com.playsensor.app.level.LevelConfig;

import java.util.List;

public class CollisionSystem {

    public static boolean resolveWallCollisions(Ball ball, LevelConfig levelConfig, SoundManager soundManager) {
        List<Rectangle> walls = levelConfig.getWalls();
        Vector2 pos = ball.getPosition();
        Vector2 vel = ball.getVelocity();
        float radius = ball.getRadius();

        boolean collided = false;

        for (int iter = 0; iter < 3; iter++) {
            for (Rectangle wall : walls) {
                float closestX = MathUtils.clamp(pos.x, wall.x, wall.x + wall.width);
                float closestY = MathUtils.clamp(pos.y, wall.y, wall.y + wall.height);

                float dx = pos.x - closestX;
                float dy = pos.y - closestY;
                float distanceSq = dx * dx + dy * dy;

                if (distanceSq < radius * radius) {
                    float distance = (float) Math.sqrt(distanceSq);

                    float normalX, normalY;
                    float overlap;

                    if (distance > 0.0001f) {
                        normalX = dx / distance;
                        normalY = dy / distance;
                        overlap = radius - distance;
                    } else {
                        float distLeft = pos.x - wall.x;
                        float distRight = (wall.x + wall.width) - pos.x;
                        float distBottom = pos.y - wall.y;
                        float distTop = (wall.y + wall.height) - pos.y;

                        float minDist = Math.min(Math.min(distLeft, distRight), Math.min(distBottom, distTop));

                        if (minDist == distLeft) {
                            normalX = -1; normalY = 0; overlap = radius + distLeft;
                        } else if (minDist == distRight) {
                            normalX = 1; normalY = 0; overlap = radius + distRight;
                        } else if (minDist == distBottom) {
                            normalX = 0; normalY = -1; overlap = radius + distBottom;
                        } else {
                            normalX = 0; normalY = 1; overlap = radius + distTop;
                        }
                    }

                    pos.x += normalX * overlap;
                    pos.y += normalY * overlap;

                    float velDotNormal = vel.x * normalX + vel.y * normalY;
                    if (velDotNormal < 0) {
                        vel.x -= velDotNormal * normalX;
                        vel.y -= velDotNormal * normalY;
                        collided = true;
                    }
                }
            }
        }

        if (collided && soundManager != null) {
            soundManager.playCollisionSound();
        }

        return collided;
    }

    public static Circle getTriggeredHazardHole(Ball ball, LevelConfig levelConfig) {
        Vector2 pos = ball.getPosition();
        for (Circle hole : levelConfig.getHazardHoles()) {
            float dx = pos.x - hole.x;
            float dy = pos.y - hole.y;
            float distSq = dx * dx + dy * dy;
            float triggerRadius = hole.radius * 0.70f;
            if (distSq < triggerRadius * triggerRadius) {
                return hole;
            }
        }
        return null;
    }

    public static boolean isBallInGoalHole(Ball ball, LevelConfig levelConfig) {
        Vector2 pos = ball.getPosition();
        Circle goal = levelConfig.getGoalHole();
        if (goal == null) return false;
        float dx = pos.x - goal.x;
        float dy = pos.y - goal.y;
        float distSq = dx * dx + dy * dy;
        float triggerRadius = goal.radius * 0.70f;
        return distSq < triggerRadius * triggerRadius;
    }
}
