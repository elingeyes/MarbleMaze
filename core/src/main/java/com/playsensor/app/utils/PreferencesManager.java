package com.playsensor.app.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public class PreferencesManager {
    private static final String PREF_NAME = "PlaySensorPrefs";
    private static final String KEY_UNLOCKED_LEVEL = "unlocked_level";
    private static final String KEY_SENSITIVITY = "sensitivity";
    private static final String KEY_MUSIC_ENABLED = "music_enabled";
    private static final String KEY_SOUND_ENABLED = "sound_enabled";
    private static final String KEY_TUTORIAL_SHOWN = "tutorial_shown";
    private static final String KEY_CALIB_X = "calib_x";
    private static final String KEY_CALIB_Y = "calib_y";

    private final Preferences prefs;

    public PreferencesManager() {
        prefs = Gdx.app.getPreferences(PREF_NAME);
    }

    public int getUnlockedLevel() {
        return prefs.getInteger(KEY_UNLOCKED_LEVEL, 1);
    }

    public void setUnlockedLevel(int level) {
        if (level > getUnlockedLevel()) {
            prefs.putInteger(KEY_UNLOCKED_LEVEL, level);
            prefs.flush();
        }
    }

    public float getSensitivity() {
        return prefs.getFloat(KEY_SENSITIVITY, 1.0f);
    }

    public void setSensitivity(float sensitivity) {
        prefs.putFloat(KEY_SENSITIVITY, sensitivity);
        prefs.flush();
    }

    public boolean isMusicEnabled() {
        return prefs.getBoolean(KEY_MUSIC_ENABLED, true);
    }

    public void setMusicEnabled(boolean enabled) {
        prefs.putBoolean(KEY_MUSIC_ENABLED, enabled);
        prefs.flush();
    }

    public boolean isSoundEnabled() {
        return prefs.getBoolean(KEY_SOUND_ENABLED, true);
    }

    public void setSoundEnabled(boolean enabled) {
        prefs.putBoolean(KEY_SOUND_ENABLED, enabled);
        prefs.flush();
    }

    public boolean isTutorialShown() {
        return prefs.getBoolean(KEY_TUTORIAL_SHOWN, false);
    }

    public void setTutorialShown(boolean shown) {
        prefs.putBoolean(KEY_TUTORIAL_SHOWN, shown);
        prefs.flush();
    }

    public float getCalibX() {
        return prefs.getFloat(KEY_CALIB_X, 0.0f);
    }

    public float getCalibY() {
        return prefs.getFloat(KEY_CALIB_Y, 0.0f);
    }

    public void setCalibration(float calibX, float calibY) {
        prefs.putFloat(KEY_CALIB_X, calibX);
        prefs.putFloat(KEY_CALIB_Y, calibY);
        prefs.flush();
    }
}
