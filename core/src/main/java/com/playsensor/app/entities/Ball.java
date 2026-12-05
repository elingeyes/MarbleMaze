package com.playsensor.app.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

public class Ball {
    private final Vector2 position;
    private final Vector2 velocity;
    private final Vector2 acceleration;
    private float radius;
    private float maxSpeed;
    private float friction;
    private float scaleScale = 1.0f; // For hole falling animation

    public Ball(float startX, float startY, float radius) {
        this.position = new Vector2(startX, startY);
        this.velocity = new Vector2(0, 0);
        this.acceleration = new Vector2(0, 0);
        this.radius = radius;
        this.maxSpeed = 350.0f;
        this.friction = 4.0f; // Friction deceleration multiplier
    }

    public void update(float inputAccelX, float inputAccelY, float sensitivity, float delta) {
        if (delta <= 0) return;

        // Base acceleration scale (units per second^2 per sensor unit)
        float accelScale = 450.0f * sensitivity;
        acceleration.set(inputAccelX * accelScale, inputAccelY * accelScale);

        // Update velocity
        velocity.x += acceleration.x * delta;
        velocity.y += acceleration.y * delta;

        // Apply friction / damping when acceleration is small or zero
        if (Math.abs(acceleration.x) < 5.0f) {
            velocity.x -= velocity.x * friction * delta;
            if (Math.abs(velocity.x) < 1.0f) velocity.x = 0;
        }
        if (Math.abs(acceleration.y) < 5.0f) {
            velocity.y -= velocity.y * friction * delta;
            if (Math.abs(velocity.y) < 1.0f) velocity.y = 0;
        }

        // Clamp to max speed
        if (velocity.len() > maxSpeed) {
            velocity.nor().scl(maxSpeed);
        }

        // Update position
        position.x += velocity.x * delta;
        position.y += velocity.y * delta;
    }

    public void render(SpriteBatch batch, Texture ballTexture) {
        float drawDiameter = radius * 2.0f * scaleScale;
        float drawX = position.x - drawDiameter / 2.0f;
        float drawY = position.y - drawDiameter / 2.0f;
        batch.draw(ballTexture, drawX, drawY, drawDiameter, drawDiameter);
    }

    public Vector2 getPosition() {
        return position;
    }

    public Vector2 getVelocity() {
        return velocity;
    }

    public float getRadius() {
        return radius;
    }

    public void setRadius(float radius) {
        this.radius = radius;
    }

    public float getMaxSpeed() {
        return maxSpeed;
    }

    public void setMaxSpeed(float maxSpeed) {
        this.maxSpeed = maxSpeed;
    }

    public void reset(float startX, float startY) {
        position.set(startX, startY);
        velocity.set(0, 0);
        acceleration.set(0, 0);
        scaleScale = 1.0f;
    }

    public void setScale(float scale) {
        this.scaleScale = scale;
    }
}
