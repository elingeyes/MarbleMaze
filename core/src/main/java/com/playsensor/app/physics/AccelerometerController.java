package com.playsensor.app.physics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.playsensor.app.utils.PreferencesManager;

public class AccelerometerController {
    private final PreferencesManager prefs;
    private float calibX;
    private float calibY;
    private float filteredX;
    private float filteredY;
    private final boolean accelerometerAvailable;

    // Smoothing factor (0.0 = total smoothing/no response, 1.0 = raw response/jittery)
    private static final float ALPHA = 0.25f;

    public AccelerometerController(PreferencesManager prefs) {
        this.prefs = prefs;
        this.calibX = prefs.getCalibX();
        this.calibY = prefs.getCalibY();
        this.accelerometerAvailable = Gdx.input.isPeripheralAvailable(Input.Peripheral.Accelerometer);
    }

    public void update(float delta) {
        float rawX = 0f;
        float rawY = 0f;

        if (accelerometerAvailable) {
            // In Android landscape mode:
            // Tilting phone right: Gdx.input.getAccelerometerY() is positive
            // Tilting phone forward (up): Gdx.input.getAccelerometerX() is negative (or positive depending on natural orientation)
            // LibGDX accelerometer mapping in landscape mode:
            // Y sensor axis corresponds to screen X tilt, X sensor axis corresponds to screen Y tilt.
            float rawSensorX = Gdx.input.getAccelerometerY();
            float rawSensorY = -Gdx.input.getAccelerometerX();

            rawX = rawSensorX - calibX;
            rawY = rawSensorY - calibY;
        }

        // Check Keyboard controls (Desktop/Emulator Fallback)
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            rawX = -5.0f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            rawX = 5.0f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            rawY = 5.0f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            rawY = -5.0f;
        }

        // Touch drag fallback
        if (Gdx.input.isTouched()) {
            float touchX = Gdx.input.getX();
            float touchY = Gdx.input.getY();
            float screenW = Gdx.graphics.getWidth();
            float screenH = Gdx.graphics.getHeight();
            // Vector from center of screen
            rawX = ((touchX - screenW / 2.0f) / (screenW / 2.0f)) * 6.0f;
            rawY = -((touchY - screenH / 2.0f) / (screenH / 2.0f)) * 6.0f;
        }

        // Deadzone check
        if (Math.abs(rawX) < 0.2f) rawX = 0f;
        if (Math.abs(rawY) < 0.2f) rawY = 0f;

        // Apply low-pass filter
        filteredX += ALPHA * (rawX - filteredX);
        filteredY += ALPHA * (rawY - filteredY);
    }

    public void calibrateCurrentPosition() {
        if (accelerometerAvailable) {
            this.calibX = Gdx.input.getAccelerometerY();
            this.calibY = -Gdx.input.getAccelerometerX();
            prefs.setCalibration(calibX, calibY);
        }
    }

    public float getAccelX() {
        return filteredX;
    }

    public float getAccelY() {
        return filteredY;
    }

    public boolean isAccelerometerAvailable() {
        return accelerometerAvailable;
    }
}
