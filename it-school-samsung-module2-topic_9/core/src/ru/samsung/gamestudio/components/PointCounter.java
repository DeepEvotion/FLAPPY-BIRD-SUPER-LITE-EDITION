package ru.samsung.gamestudio.components;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class PointCounter {

    int x, y;
    BitmapFont font;
    String label;

    public PointCounter(int x, int y) {
        this(x, y, "Score");
    }

    public PointCounter(int x, int y, String label) {
        this.x = x;
        this.y = y;
        this.label = label;

        font = new BitmapFont();
        font.getData().setScale(5f);
        font.setColor(Color.WHITE);
    }

    public void draw(Batch batch, int countOfPoints) {
        font.draw(batch, label + ": " + countOfPoints, x, y);
    }

    public void dispose() {
        font.dispose();
    }

}
