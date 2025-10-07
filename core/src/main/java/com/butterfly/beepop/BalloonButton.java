// core/src/com/butterfly/beepop/ui/BalloonButton.java
package com.butterfly.beepop;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class BalloonButton {
    public enum State { IDLE, PRESSED, LAUNCHING }
    public State state = State.IDLE;

    private final Texture balloon;
    private final BitmapFont font;
    private final String text;

    public float x, y, w, h;
    private float bobT = 0f;
    private float launchVy = 0f;

    public BalloonButton(Texture balloon, BitmapFont font, String text, float x, float y, float w, float h) {
        this.balloon = balloon;
        this.font = font;
        this.text = text;
        this.x = x; this.y = y; this.w = w; this.h = h;
    }

    public void update(float dt) {
        if (state == State.IDLE) {
            bobT += dt;
        } else if (state == State.LAUNCHING) {
            launchVy += 1200f * dt;
            y += launchVy * dt; // accelerate upward
        }
    }

    public void render(SpriteBatch batch) {
        float bob = (state == State.IDLE) ? MathUtils.sin(bobT * 2.2f) * 4f : 0f;
        float scale = (state == State.PRESSED) ? 0.94f : 1f;
        float drawW = w * scale;
        float drawH = h * scale;
        float dx = x + (w - drawW)/2f;
        float dy = y + (h - drawH)/2f + bob;

        batch.draw(balloon, dx, dy, drawW, drawH);

        // label
        font.setColor(Color.BROWN);
        font.draw(batch, text, dx + drawW/2f, dy + drawH*0.55f, 0, Align.center, false);
        font.setColor(Color.WHITE);
        font.draw(batch, text, dx + drawW/2f, dy + drawH*0.58f, 0, Align.center, false);
        font.setColor(Color.WHITE); // reset
    }

    public boolean contains(float px, float py) {
        return new Rectangle(x, y, w, h).contains(px, py);
    }

    public void press() { state = State.PRESSED; }
    public void releaseToLaunch() { state = State.LAUNCHING; }
    public boolean offTop(float worldH) { return y > worldH + h; }
}
