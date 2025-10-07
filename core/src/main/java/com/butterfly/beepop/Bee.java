package com.butterfly.beepop;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Bee {
    public Vector2 pos = new Vector2();
    public Vector2 vel = new Vector2();
    public float w = 104, h = 109;
    private Assets a;

    public Bee(Assets a, float x, float y) {
        this.a = a;
        pos.set(x, y);
        vel.set(120, 60);
        if (MathUtils.randomBoolean()) vel.x *= -1f;
    }

    public void update(float dt, float worldW, float worldH) {
        // random steering
        vel.x += MathUtils.random(-50, 50) * dt;
        vel.y += MathUtils.random(-50, 50) * dt;

        vel.limit(180);

        pos.mulAdd(vel, dt);

        // bounce
        if (pos.x < 0) { pos.x = 0; vel.x = Math.abs(vel.x); }
        if (pos.x + w > worldW) { pos.x = worldW - w; vel.x = -Math.abs(vel.x); }
        if (pos.y < 200) { pos.y = 200; vel.y = Math.abs(vel.y); } // keep off mascot area
        if (pos.y + h > worldH) { pos.y = worldH - h; vel.y = -Math.abs(vel.y); }
    }

    public void render(SpriteBatch batch) {
        Texture t = vel.x >= 0 ? a.beeRight : a.beeLeft;
        batch.draw(t, pos.x, pos.y, w, h);
    }

    public Rectangle bounds() { return new Rectangle(pos.x, pos.y, w, h); }
}
