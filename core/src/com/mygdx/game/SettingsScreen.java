package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class SettingsScreen implements Screen {
    // ИСПРАВЛЕНО: SpaceCleaner -> StarBars
    private final StarBars game;
    private final Stage stage;
    private final Texture background;
    private final TextButton musicBtn;
    private final TextButton soundBtn;

    public SettingsScreen(final StarBars game) {
        this.game = game;
        stage = new Stage(new FitViewport(1080, 1920));
        background = new Texture("textures/background.png");

        // Настройка стиля кнопок
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = new BitmapFont();
        style.up = new TextureRegionDrawable(new Texture("textures/button_background_short.png"));

        // Создаем кнопки
        musicBtn = new TextButton("music: " + (game.isMusicOn ? "on" : "off"), style);
        soundBtn = new TextButton("sound: " + (game.isSoundOn ? "on" : "off"), style);
        TextButton clearBtn = new TextButton("clear records", style);
        TextButton returnBtn = new TextButton("return", style);

        // Позиционирование (по центру)
        musicBtn.setPosition(1080/2f - musicBtn.getWidth()/2, 1100);
        soundBtn.setPosition(1080/2f - soundBtn.getWidth()/2, 950);
        clearBtn.setPosition(1080/2f - clearBtn.getWidth()/2, 800);
        returnBtn.setPosition(1080/2f - returnBtn.getWidth()/2, 600);

        stage.addActor(musicBtn);
        stage.addActor(soundBtn);
        stage.addActor(clearBtn);
        stage.addActor(returnBtn);

        // Логика нажатий
        musicBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.toggleMusic();
                musicBtn.setText("music: " + (game.isMusicOn ? "on" : "off"));
            }
        });

        soundBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.toggleSound();
                soundBtn.setText("sound: " + (game.isSoundOn ? "on" : "off"));
            }
        });

        clearBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                for (int i = 0; i < 5; i++) {
                    game.prefs.putInteger("score" + i, 0);
                }
                game.prefs.flush();
            }
        });

        returnBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuScreen(game));
            }
        });
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage); // Включаем обработку нажатий
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);

        game.batch.begin();
        game.batch.draw(background, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
        background.dispose();
    }
}