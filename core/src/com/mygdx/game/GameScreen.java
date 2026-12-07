package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class GameScreen implements Screen {
    // ИСПРАВЛЕНО: SpaceCleaner заменен на StarBars
    private final StarBars game;

    private Texture bgTexture, shipTexture, bulletTexture, trashTexture, heartTexture, pauseTexture;
    private Sprite shipSprite;
    private Array<Sprite> bullets, trashArray;
    private Array<Rectangle> trashRects, bulletRects;
    private Rectangle shipRect;

    private int score, lives;
    private float spawnTimer, shootTimer;
    private boolean isPaused = false;
    private BitmapFont font;

    private Stage pauseStage;

    // ИСПРАВЛЕНО: параметр конструктора теперь StarBars
    public GameScreen(final StarBars game) {
        this.game = game;

        bgTexture = new Texture("textures/background.png");
        shipTexture = new Texture("textures/ship.png");
        bulletTexture = new Texture("textures/bullet.png");
        trashTexture = new Texture("textures/trash.png");
        heartTexture = new Texture("textures/life.png");
        pauseTexture = new Texture("textures/pause_icon.png");

        shipSprite = new Sprite(shipTexture);
        shipSprite.setSize(100, 100);
        shipSprite.setPosition(540 - 50, 200);

        shipRect = new Rectangle();
        bullets = new Array<>();
        bulletRects = new Array<>();
        trashArray = new Array<>();
        trashRects = new Array<>();

        score = 0;
        lives = 3;
        spawnTimer = 0;
        shootTimer = 0;

        font = new BitmapFont();
        font.getData().setScale(3);

        pauseStage = new Stage(new FitViewport(1080, 1920));
    }

    @Override
    public void show() {
        // Обязательный метод интерфейса Screen
    }

    @Override
    public void hide() {
        // Обязательный метод интерфейса Screen
    }

    @Override
    public void render(float delta) {
        if (isPaused) {
            ScreenUtils.clear(0, 0, 0, 1);
            game.batch.begin();
            game.batch.draw(bgTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            game.batch.end();
            drawPauseMenu();
            return;
        }

        // Управление кораблем (свайп)
        if (Gdx.input.isTouched()) {
            float touchX = Gdx.input.getX();
            float touchY = Gdx.graphics.getHeight() - Gdx.input.getY();

            // Корабль двигается только в нижней половине экрана
            if (touchY < Gdx.graphics.getHeight() / 2f) {
                shipSprite.setX(touchX - shipSprite.getWidth() / 2f);
                if (shipSprite.getX() < 0) shipSprite.setX(0);
                if (shipSprite.getX() > 1080 - shipSprite.getWidth()) shipSprite.setX(1080 - shipSprite.getWidth());
            }
        }

        // Стрельба
        shootTimer += delta;
        if (shootTimer > 0.5f) {
            shootTimer = 0;
            Sprite bullet = new Sprite(bulletTexture);
            bullet.setSize(20, 40);
            bullet.setPosition(shipSprite.getX() + shipSprite.getWidth()/2 - 10, shipSprite.getY() + shipSprite.getHeight());
            bullets.add(bullet);

            Rectangle bRect = new Rectangle(bullet.getX(), bullet.getY(), bullet.getWidth(), bullet.getHeight());
            bulletRects.add(bRect);

            if (game.isSoundOn) game.shootSound.play(0.5f);
        }

        // Движение пуль
        for (int i = 0; i < bullets.size; i++) {
            Sprite b = bullets.get(i);
            b.translateY(15);
            bulletRects.get(i).setPosition(b.getX(), b.getY());

            if (b.getY() > 1920) {
                bullets.removeIndex(i);
                bulletRects.removeIndex(i);
                i--;
            }
        }

        // Спавн мусора
        spawnTimer += delta;
        if (spawnTimer > 1.2f) {
            spawnTimer = 0;
            Sprite t = new Sprite(trashTexture);
            t.setSize(80, 80);
            t.setPosition(MathUtils.random(0, 1080 - 80), 1920);
            trashArray.add(t);

            Rectangle tRect = new Rectangle(t.getX(), t.getY(), t.getWidth(), t.getHeight());
            trashRects.add(tRect);
        }

        // Движение мусора и коллизии
        for (int i = 0; i < trashArray.size; i++) {
            Sprite t = trashArray.get(i);
            t.translateY(-8);
            trashRects.get(i).setPosition(t.getX(), t.getY());

            boolean destroyed = false;
            for (int j = 0; j < bullets.size; j++) {
                if (trashRects.get(i).overlaps(bulletRects.get(j))) {
                    if (game.isSoundOn) game.destroySound.play(0.5f);
                    bullets.removeIndex(j);
                    bulletRects.removeIndex(j);
                    trashArray.removeIndex(i);
                    trashRects.removeIndex(i);
                    score += 10;
                    destroyed = true;
                    break;
                }
            }
            if (destroyed) continue;

            if (trashRects.get(i).overlaps(new Rectangle(shipSprite.getX(), shipSprite.getY(), shipSprite.getWidth(), shipSprite.getHeight()))) {
                lives--;
                trashArray.removeIndex(i);
                trashRects.removeIndex(i);
                i--;
                if (lives <= 0) {
                    gameOver();
                    return;
                }
            }

            if (t.getY() < -100) {
                trashArray.removeIndex(i);
                trashRects.removeIndex(i);
                i--;
            }
        }

        // Отрисовка
        ScreenUtils.clear(0, 0, 0, 1);
        game.batch.begin();
        game.batch.draw(bgTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        shipSprite.draw(game.batch);
        for (Sprite b : bullets) b.draw(game.batch);
        for (Sprite t : trashArray) t.draw(game.batch);

        font.draw(game.batch, "Score: " + score, 50, 1850);
        for (int i = 0; i < lives; i++) {
            game.batch.draw(heartTexture, 800 + (i * 60), 1800, 50, 50);
        }
        game.batch.draw(pauseTexture, 950, 1750, 80, 80);

        game.batch.end();

        if (Gdx.input.justTouched()) {
            float touchX = Gdx.input.getX();
            float touchY = Gdx.graphics.getHeight() - Gdx.input.getY();
            if (touchX > 950 && touchX < 1030 && touchY > 1750 && touchY < 1830) {
                isPaused = true;
            }
        }
    }

    private void drawPauseMenu() {
        game.batch.begin();
        font.draw(game.batch, "PAUSED", 450, 1000);
        font.draw(game.batch, "Tap to resume", 400, 900);
        game.batch.end();

        if (Gdx.input.justTouched()) {
            isPaused = false;
        }
    }

    private void gameOver() {
        int[] scores = new int[5];
        for (int i = 0; i < 5; i++) {
            scores[i] = game.prefs.getInteger("score" + i, 0);
        }

        if (score > 0) {
            scores[4] = score;
            java.util.Arrays.sort(scores);
            for(int i = 0; i < 5 / 2; i++) {
                int temp = scores[i];
                scores[i] = scores[4 - i];
                scores[4 - i] = temp;
            }
        }

        for(int i = 0; i < 5; i++) {
            game.prefs.putInteger("score" + i, scores[i]);
        }
        game.prefs.flush();

        game.setScreen(new GameOverScreen(game, score));
    }

    @Override
    public void resize(int width, int height) {
        pauseStage.getViewport().update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void dispose() {
        bgTexture.dispose();
        shipTexture.dispose();
        bulletTexture.dispose();
        trashTexture.dispose();
        heartTexture.dispose();
        pauseTexture.dispose();
        font.dispose();
        pauseStage.dispose();
    }
}