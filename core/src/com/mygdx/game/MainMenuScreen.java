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

public class MainMenuScreen implements Screen {
    // ИСПРАВЛЕНО: SpaceCleaner -> StarBars
    private final StarBars game;
    private final Stage stage;
    private final Texture background;

    public MainMenuScreen(final StarBars game) {
        this.game = game;
        stage = new Stage(new FitViewport(1080, 1920));
        background = new Texture("textures/background.png");

        // Настройка стиля кнопок
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = new BitmapFont();
        style.up = new TextureRegionDrawable(new Texture("textures/button_background_long.png"));

        // Создание кнопок
        TextButton startBtn = new TextButton("start", style);
        TextButton settingsBtn = new TextButton("settings", style);
        TextButton exitBtn = new TextButton("exit", style);

        // Позиционирование (по центру экрана 1080x1920)
        float centerX = 1080 / 2f;
        startBtn.setPosition(centerX - startBtn.getWidth() / 2, 1000);
        settingsBtn.setPosition(centerX - settingsBtn.getWidth() / 2, 850);
        exitBtn.setPosition(centerX - exitBtn.getWidth() / 2, 700);

        stage.addActor(startBtn);
        stage.addActor(settingsBtn);
        stage.addActor(exitBtn);

        // Логика кнопок
        startBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });

        settingsBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsScreen(game));
            }
        });

        exitBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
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