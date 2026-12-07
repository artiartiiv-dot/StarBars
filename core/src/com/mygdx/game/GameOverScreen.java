package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class GameOverScreen implements Screen {
    // ИСПРАВЛЕНО: SpaceCleaner заменен на StarBars
    private final StarBars game;
    private final Stage stage;
    private final Texture background;
    private final BitmapFont font;
    private final int finalScore;

    public GameOverScreen(final StarBars game, int score) {
        this.game = game;
        this.finalScore = score;

        stage = new Stage(new FitViewport(1080, 1920));
        background = new Texture("textures/background.png");

        font = new BitmapFont();
        font.getData().setScale(4);

        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = new BitmapFont();
        style.up = new com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(new Texture("textures/button_background_short.png"));

        TextButton menuBtn = new TextButton("Menu", style);
        menuBtn.setPosition(1080/2f - menuBtn.getWidth()/2, 400);
        stage.addActor(menuBtn);

        menuBtn.addListener(new com.badlogic.gdx.scenes.scene2d.utils.ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                game.setScreen(new MainMenuScreen(game));
            }
        });
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);

        game.batch.begin();
        game.batch.draw(background, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        font.draw(game.batch, "GAME OVER", 350, 1600);
        font.draw(game.batch, "Your score: " + finalScore, 300, 1500);

        font.draw(game.batch, "Last records:", 350, 1300);
        for (int i = 0; i < 5; i++) {
            int sc = game.prefs.getInteger("score" + i, 0);
            font.draw(game.batch, (i+1) + ". " + sc, 400, 1200 - (i * 80));
        }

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

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
        background.dispose();
        font.dispose();
    }
}