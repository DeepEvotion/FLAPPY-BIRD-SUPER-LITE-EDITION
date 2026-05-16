package ru.samsung.gamestudio.screens;

import static ru.samsung.gamestudio.MyGdxGame.SCR_HEIGHT;
import static ru.samsung.gamestudio.MyGdxGame.SCR_WIDTH;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.utils.ScreenUtils;

import ru.samsung.gamestudio.characters.Bird;
import ru.samsung.gamestudio.characters.Bonus;
import ru.samsung.gamestudio.components.MovingBackground;
import ru.samsung.gamestudio.MyGdxGame;
import ru.samsung.gamestudio.components.PointCounter;
import ru.samsung.gamestudio.characters.Tube;

public class ScreenGame implements Screen {

    final int pointCounterMarginTop = 60;
    final int pointCounterMarginRight = 400;

    MyGdxGame myGdxGame;

    Bird bird;
    PointCounter pointCounter;
    PointCounter livesCounter;
    PointCounter bonusCounter;
    MovingBackground background;
    Bonus bonus;

    int tubeCount = 3;
    Tube[] tubes;

    int gamePoints;
    boolean isGameOver;
    int lives;
    float invulnerableUntilSeconds;
    int lastDifficultyPoints;
    int bonusesCollected;

    public ScreenGame(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;

        initTubes();
        background = new MovingBackground("backgrounds/game_bg.png");
        bird = new Bird(20, SCR_HEIGHT / 2, 10, 250, 200);
        pointCounter = new PointCounter(SCR_WIDTH - pointCounterMarginRight, SCR_HEIGHT - pointCounterMarginTop);
        livesCounter = new PointCounter(40, SCR_HEIGHT - pointCounterMarginTop, "Lives");
        bonusCounter = new PointCounter(40, SCR_HEIGHT - pointCounterMarginTop - 70, "Bonuses");
        bonus = new Bonus();
    }


    @Override
    public void show() {
        gamePoints = 0;
        isGameOver = false;
        lives = 3;
        invulnerableUntilSeconds = 0f;
        lastDifficultyPoints = -1;
        bonusesCollected = 0;
        bird.setY(SCR_HEIGHT / 2);
        initTubes();
        bonus.setSpeed(10);
    }

    @Override
    public void render(float delta) {

        if (isGameOver) {
            myGdxGame.screenRestart.gamePoints = gamePoints;
            myGdxGame.setScreen(myGdxGame.screenRestart);
        }

        if (Gdx.input.justTouched()) {
            bird.onClick();
        }

        applyDifficultyIfNeeded();

        background.move();
        bird.fly();
        bonus.move();

        float nowSeconds = com.badlogic.gdx.utils.TimeUtils.nanoTime() / 1_000_000_000f;
        boolean isInvulnerable = nowSeconds < invulnerableUntilSeconds;

        if (!bird.isInField() && !isInvulnerable) {
            loseLifeOrGameOver();
        }
        for (Tube tube : tubes) {
            boolean respawned = tube.moveAndCheckRespawn();
            if (respawned && !bonus.isActive() && Math.random() < 0.65) {
                bonus.spawnNearTube(tube);
            }
            if (!isInvulnerable && tube.isHit(bird)) {
                loseLifeOrGameOver();
            } else if (tube.needAddPoint(bird)) {
                gamePoints += 1;
                tube.setPointReceived();
            }
        }

        if (bonus.isCollectedBy(bird)) {
            bonusesCollected += 1;
            if (bonus.getType() == Bonus.Type.LIFE) {
                lives = Math.min(5, lives + 1);
            } else {
                gamePoints += 3;
            }
        }

        ScreenUtils.clear(1, 0, 0, 1);
        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        myGdxGame.batch.begin();

        background.draw(myGdxGame.batch);
        bird.draw(myGdxGame.batch);
        for (Tube tube : tubes) tube.draw(myGdxGame.batch);
        bonus.draw(myGdxGame.batch);
        pointCounter.draw(myGdxGame.batch, gamePoints);
        livesCounter.draw(myGdxGame.batch, lives);
        bonusCounter.draw(myGdxGame.batch, bonusesCollected);

        myGdxGame.batch.end();
    }

    @Override
    public void resize(int width, int height) {

    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {
        bird.dispose();
        background.dispose();
        pointCounter.dispose();
        livesCounter.dispose();
        bonusCounter.dispose();
        bonus.dispose();
        for (int i = 0; i < tubeCount; i++) {
            tubes[i].dispose();
        }
    }

    void initTubes() {
        tubes = new Tube[tubeCount];
        for (int i = 0; i < tubeCount; i++) {
            tubes[i] = new Tube(tubeCount, i);
        }
    }

    void loseLifeOrGameOver() {
        lives -= 1;
        if (lives <= 0) {
            isGameOver = true;
            return;
        }

        bird.setY(SCR_HEIGHT / 2);
        initTubes();
        lastDifficultyPoints = -1;
        invulnerableUntilSeconds = com.badlogic.gdx.utils.TimeUtils.nanoTime() / 1_000_000_000f + 1.2f;
    }

    void applyDifficultyIfNeeded() {
        if (lastDifficultyPoints == gamePoints) return;
        lastDifficultyPoints = gamePoints;

        int speed = 10 + gamePoints / 5;
        if (speed > 25) speed = 25;

        int gapHeight = 400 - gamePoints * 6;
        if (gapHeight < 220) gapHeight = 220;

        for (Tube tube : tubes) {
            tube.setDifficulty(speed, gapHeight);
        }

        bonus.setSpeed(speed);
    }

}
