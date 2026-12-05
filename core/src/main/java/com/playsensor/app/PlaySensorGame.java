package com.playsensor.app;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.playsensor.app.audio.SoundManager;
import com.playsensor.app.screens.MainMenuScreen;
import com.playsensor.app.utils.PreferencesManager;

public class PlaySensorGame extends Game {
    private SpriteBatch batch;
    private PreferencesManager preferencesManager;
    private SoundManager soundManager;

    @Override
    public void create() {
        batch = new SpriteBatch();
        preferencesManager = new PreferencesManager();
        soundManager = new SoundManager(preferencesManager);
        soundManager.startBackgroundMusic();
        setScreen(new MainMenuScreen(this));
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public PreferencesManager getPreferencesManager() {
        return preferencesManager;
    }

    public SoundManager getSoundManager() {
        return soundManager;
    }

    @Override
    public void pause() {
        super.pause();
        if (soundManager != null) {
            soundManager.pauseBackgroundMusic();
        }
    }

    @Override
    public void resume() {
        super.resume();
        if (soundManager != null) {
            soundManager.resumeBackgroundMusic();
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        if (soundManager != null) {
            soundManager.dispose();
        }
        if (batch != null) {
            batch.dispose();
        }
    }
}
