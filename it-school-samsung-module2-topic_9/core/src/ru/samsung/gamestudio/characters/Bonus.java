package ru.samsung.gamestudio.characters;

import static ru.samsung.gamestudio.MyGdxGame.SCR_HEIGHT;
import static ru.samsung.gamestudio.MyGdxGame.SCR_WIDTH;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;

import java.util.Random;

public class Bonus {

    public enum Type {
        COIN,
        LIFE
    }

    Texture texture;
    Random random = new Random();

    int x;
    int y;
    int size;
    int speed;
    boolean active;
    Type type;

    public Bonus() {
        this.size = 64;
        this.speed = 10;
        this.active = false;
        this.type = Type.COIN;
        this.texture = createTexture(type, size);
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public boolean isActive() {
        return active;
    }

    public void spawnNearTube(Tube tube) {
        active = true;

        type = random.nextFloat() < 0.2f ? Type.LIFE : Type.COIN;
        texture.dispose();
        texture = createTexture(type, size);

        // Appear slightly after tube entrance, around the gap center
        x = tube.getX() + tube.getWidth() + 80;
        int spread = Math.max(40, tube.getGapHeight() / 3);
        y = tube.getGapY() - size / 2 + random.nextInt(spread * 2 + 1) - spread;

        if (y < 0) y = 0;
        if (y > SCR_HEIGHT - size) y = SCR_HEIGHT - size;
        if (x < 0) x = 0;
        if (x > SCR_WIDTH - size) x = SCR_WIDTH - size;
    }

    public void move() {
        if (!active) return;
        x -= speed;
        if (x < -size) active = false;
    }

    public void draw(Batch batch) {
        if (!active) return;
        batch.draw(texture, x, y, size, size);
    }

    public boolean isCollectedBy(Bird bird) {
        if (!active) return false;
        boolean overlapX = bird.x + bird.width >= x && bird.x <= x + size;
        boolean overlapY = bird.y + bird.height >= y && bird.y <= y + size;
        if (overlapX && overlapY) {
            active = false;
            return true;
        }
        return false;
    }

    public Type getType() {
        return type;
    }

    public void dispose() {
        texture.dispose();
    }

    private static Texture createTexture(Type type, int size) {
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);
        pixmap.setColor(0, 0, 0, 0);
        pixmap.fill();
        pixmap.setBlending(Pixmap.Blending.SourceOver);

        Color main = type == Type.LIFE ? new Color(0.25f, 0.95f, 0.35f, 1f) : new Color(1f, 0.85f, 0.15f, 1f);
        Color border = type == Type.LIFE ? new Color(0.05f, 0.55f, 0.15f, 1f) : new Color(0.75f, 0.5f, 0.05f, 1f);

        int r = size / 2 - 3;
        int cx = size / 2;
        int cy = size / 2;

        pixmap.setColor(main);
        fillCircle(pixmap, cx, cy, r);
        pixmap.setColor(border);
        drawCircle(pixmap, cx, cy, r);

        if (type == Type.LIFE) {
            pixmap.setColor(Color.WHITE);
            int bar = Math.max(3, size / 10);
            int arm = Math.max(10, size / 3);
            pixmap.fillRectangle(cx - bar / 2, cy - arm / 2, bar, arm);
            pixmap.fillRectangle(cx - arm / 2, cy - bar / 2, arm, bar);
        } else {
            pixmap.setColor(new Color(1f, 0.96f, 0.65f, 1f));
            pixmap.fillRectangle(cx - 3, cy - r / 2, 6, r);
        }

        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    private static void fillCircle(Pixmap pixmap, int cx, int cy, int r) {
        int r2 = r * r;
        for (int y = -r; y <= r; y++) {
            for (int x = -r; x <= r; x++) {
                if (x * x + y * y <= r2) {
                    pixmap.drawPixel(cx + x, cy + y);
                }
            }
        }
    }

    private static void drawCircle(Pixmap pixmap, int cx, int cy, int r) {
        int r2 = r * r;
        int inner = (r - 2) * (r - 2);
        for (int y = -r; y <= r; y++) {
            for (int x = -r; x <= r; x++) {
                int d = x * x + y * y;
                if (d <= r2 && d >= inner) {
                    pixmap.drawPixel(cx + x, cy + y);
                }
            }
        }
    }
}

