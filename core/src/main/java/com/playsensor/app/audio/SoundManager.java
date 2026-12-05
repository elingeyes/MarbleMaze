package com.playsensor.app.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.playsensor.app.utils.PreferencesManager;

public class SoundManager {

    private Sound collisionSound;
    private Sound fallSound;
    private Sound victorySound;
    private Sound clickSound;
    private Music backgroundMusic;

    private final PreferencesManager prefs;
    private float collisionCooldown = 0f;
    private static final float COLLISION_MIN_INTERVAL = 0.22f;

    public SoundManager(PreferencesManager prefs) {
        this.prefs = prefs;

        // Load audio files from assets root
        collisionSound = loadSound("collision.wav");
        fallSound = loadSound("fall.wav");
        victorySound = loadSound("victory.wav");
        clickSound = loadSound("click.mp3");
        backgroundMusic = loadMusic("game.mp3");

        if (backgroundMusic != null) {
            backgroundMusic.setLooping(true);
            backgroundMusic.setVolume(0.45f);
        }
    }

    private Sound loadSound(String path) {
        try {
            if (Gdx.files.internal(path).exists()) {
                return Gdx.audio.newSound(Gdx.files.internal(path));
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private Music loadMusic(String path) {
        try {
            if (Gdx.files.internal(path).exists()) {
                return Gdx.audio.newMusic(Gdx.files.internal(path));
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public void update(float delta) {
        if (collisionCooldown > 0) {
            collisionCooldown -= delta;
        }
    }

    public void playCollisionSound() {
        if (prefs.isSoundEnabled() && collisionCooldown <= 0) {
            if (collisionSound != null) {
                collisionSound.play(0.7f);
            }
            collisionCooldown = COLLISION_MIN_INTERVAL;
        }
    }

    public void playFallSound() {
        if (prefs.isSoundEnabled()) {
            if (fallSound != null) {
                fallSound.play(0.9f);
            } else if (clickSound != null) {
                clickSound.play(0.5f);
            }
        }
    }

    public void playVictorySound() {
        if (prefs.isSoundEnabled()) {
            if (victorySound != null) {
                victorySound.play(1.0f);
            } else if (clickSound != null) {
                clickSound.play(0.8f);
            }
        }
    }

    public void playClickSound() {
        if (prefs.isSoundEnabled() && clickSound != null) {
            clickSound.play(0.7f);
        }
    }

    public void startBackgroundMusic() {
        if (prefs.isMusicEnabled() && backgroundMusic != null && !backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
    }

    public void stopBackgroundMusic() {
        if (backgroundMusic != null && backgroundMusic.isPlaying()) {
            backgroundMusic.stop();
        }
    }

    public void pauseBackgroundMusic() {
        if (backgroundMusic != null && backgroundMusic.isPlaying()) {
            backgroundMusic.pause();
        }
    }

    public void resumeBackgroundMusic() {
        if (prefs.isMusicEnabled() && backgroundMusic != null && !backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
    }

    public void dispose() {
        if (collisionSound != null) collisionSound.dispose();
        if (fallSound != null) fallSound.dispose();
        if (victorySound != null) victorySound.dispose();
        if (clickSound != null) clickSound.dispose();
        if (backgroundMusic != null) backgroundMusic.dispose();
    }
}
