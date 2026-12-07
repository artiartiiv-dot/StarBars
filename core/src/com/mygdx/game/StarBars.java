package com.mygdx.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class StarBars extends Game {
    public SpriteBatch batch;
    public Music backgroundMusic;
    public Sound shootSound, destroySound;
    public Preferences prefs;

    // Настройки звука
    public boolean isMusicOn = true;
    public boolean isSoundOn = true;

    @Override
    public void create() {
        batch = new SpriteBatch();
        prefs = Gdx.app.getPreferences("SpaceCleanerPrefs");

        // Загрузка настроек звука из сохранения
        isMusicOn = prefs.getBoolean("music", true);
        isSoundOn = prefs.getBoolean("sound", true);

        // Загрузка аудио (убедитесь, что файлы лежат в assets/sounds/)
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("sounds/background_music.mp3"));
        backgroundMusic.setLooping(true);

        shootSound = Gdx.audio.newSound(Gdx.files.internal("sounds/shoot.mp3"));
        destroySound = Gdx.audio.newSound(Gdx.files.internal("sounds/destroy.mp3"));

        // Включаем музыку, если она была включена в настройках
        if (isMusicOn) {
            backgroundMusic.play();
        }

        // Установка первого экрана (Главное меню)
        this.setScreen(new MainMenuScreen(this));
    }

    public void toggleMusic() {
        isMusicOn = !isMusicOn;
        prefs.putBoolean("music", isMusicOn);
        prefs.flush();
        if (isMusicOn) {
            backgroundMusic.play();
        } else {
            backgroundMusic.pause();
        }
    }

    public void toggleSound() {
        isSoundOn = !isSoundOn;
        prefs.putBoolean("sound", isSoundOn);
        prefs.flush();
    }

    @Override
    public void render() {
        super.render(); // Отрисовка текущего экрана
    }

    @Override
    public void dispose() {
        batch.dispose();
        backgroundMusic.dispose();
        shootSound.dispose();
        destroySound.dispose();
    }
}