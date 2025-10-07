package com.butterfly.beepop;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Balloon {
    public enum State { GROWING, FLOATING, POPPING, DEAD }
    public State state = State.GROWING;

    public Vector2 pos = new Vector2();      // bottom-left when drawing
    public float width, height;              // scaled
    public int colorIndex;                   // 0 y, 1 g, 2 b
    public float growth = 1f;                // scale multiplier
    public float maxScale = 1.6f;            // cap
    public float floatSpeed = 120f;

    private float popTimer = 0f;

    private Assets a;

    public Balloon(Assets a, float x, float y) {
        this.a = a;
        this.colorIndex = MathUtils.random(0, 2);
        Texture tex = getTexture();
        this.width = tex.getWidth();
        this.height = tex.getHeight();
        // position so center at touch
        this.pos.set(x - width/2f, y - height/2f);
    }

    public Texture getTexture() {
        if (colorIndex == 0) return a.yellowBalloon;
        if (colorIndex == 1) return a.greenBalloon;
        return a.blueBalloon;
    }

    public void updateGrowing(float dt, float pointerX, float pointerY) {
        // stick to finger while growing
        Texture t = getTexture();
        width = t.getWidth() * growth;
        height = t.getHeight() * growth;
        pos.set(pointerX - width/2f, pointerY - height/2f);

        growth += dt * 0.9f;
        if (growth > maxScale) growth = maxScale;
    }

    public void release() {
        state = State.FLOATING;
    }

    public void update(float dt) {
        if (state == State.FLOATING) {
            pos.y += floatSpeed * dt * (0.8f + growth * 0.4f);
        } else if (state == State.POPPING) {
            popTimer += dt;
            if (popTimer > 0.25f * 3f) state = State.DEAD;
        }
    }

    public void render(SpriteBatch batch) {
        if (state == State.POPPING) {
            Texture t = popTimer < 0.25f ? a.exp1 : popTimer < 0.5f ? a.exp2 : a.exp3;
            float s = Math.max(width, height) * 0.9f;
            batch.draw(t, centerX()-s/2f, centerY()-s/2f, s, s);
        } else {
            Texture t = getTexture();
            batch.draw(t, pos.x, pos.y, width, height);
        }
    }

    public Rectangle rect() { return new Rectangle(pos.x, pos.y, width, height); }
    public float centerX() { return pos.x + width/2f; }
    public float centerY() { return pos.y + height/2f; }

    public boolean overlaps(Rectangle bee) {
        // approximate balloon with circle for nicer collision
        Circle c = new Circle(centerX(), centerY(), Math.max(width, height) * 0.38f);
        return Intersector.overlaps(c, bee);
    }

    public void pop() { state = State.POPPING; popTimer = 0f; }
    public boolean outTop(float H) { return pos.y > H; }
}
