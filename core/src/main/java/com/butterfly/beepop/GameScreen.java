// core/src/com/butterfly/beepop/screens/GameScreen.java
package com.butterfly.beepop;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Align;


public class GameScreen extends ScreenAdapter {
    private static final float WORLD_W = 600f;
    private static final float WORLD_H = 900f;

    private final BeePopGame game;
    private final SpriteBatch batch;
    private final OrthographicCamera cam;

    // Entities
    private final Array<Bee> bees = new Array<>();
    private final Array<Balloon> balloons = new Array<>();

    // UI
    private final Rectangle btnPause  = new Rectangle(WORLD_W - 90 - 16, WORLD_H - 95 - 16, 91, 95);
    private final Rectangle btnVolume = new Rectangle(WORLD_W - 90 - 16 - 16 - 92, WORLD_H - 97 - 16, 92, 97);
    private final Rectangle btnBack   = new Rectangle(16, WORLD_H - 16 - 96, 96, 96);

    // Game state
    private boolean paused = false;
    private boolean gameOver = false;
    private int score = 0;

    // Lives
    private int lives = 3;
    private float invulnTimer = 0f; // brief invulnerability after a life is lost

    // Touch state
    private boolean touching = false;
    private float touchX, touchY;
    private Balloon activeBalloon = null;

    public GameScreen(BeePopGame game) {
        this.game = game;
        this.batch = game.batch;

        cam = new OrthographicCamera();
        cam.setToOrtho(false, WORLD_W, WORLD_H);

        // Spawn N bees (1..3) spaced across the top half
        int beeCount = Math.max(1, Math.min(3, game.prefs.getInteger("bee_count", 1)));
        float[] xs = new float[]{ WORLD_W*0.25f - 52f, WORLD_W*0.5f - 52f, WORLD_W*0.75f - 52f };
        float startY = WORLD_H * 0.65f;
        for (int i = 0; i < beeCount; i++) {
            Bee b = new Bee(game.assets, xs[i], startY - i * 60f);
            bees.add(b);
        }

        Gdx.input.setInputProcessor(new Input());
    }

    private class Input extends InputAdapter {
        @Override public boolean touchDown (int screenX, int screenY, int pointer, int button) {
            if (gameOver) { reset(); return true; }

            float x = cam.unproject(new com.badlogic.gdx.math.Vector3(screenX, screenY, 0)).x;
            float y = cam.unproject(new com.badlogic.gdx.math.Vector3(screenX, screenY, 0)).y;

            // UI buttons
            if (btnBack.contains(x, y))   { game.setScreen(new MainMenuScreen(game)); return true; }
            if (btnPause.contains(x, y))  { paused = !paused; return true; }
            if (btnVolume.contains(x, y)) { game.toggleMute(); return true; }
            if (paused) return true;

            touching = true; touchX = x; touchY = y;

            // Spawn a growing balloon at touch
            activeBalloon = new Balloon(game.assets, x, y);
            balloons.add(activeBalloon);

            // No life deduction here (centralized in update()).
            return true;
        }

        @Override public boolean touchDragged (int screenX, int screenY, int pointer) {
            float x = cam.unproject(new com.badlogic.gdx.math.Vector3(screenX, screenY, 0)).x;
            float y = cam.unproject(new com.badlogic.gdx.math.Vector3(screenX, screenY, 0)).y;
            touchX = x; touchY = y;

            if (touching && activeBalloon != null && activeBalloon.state == Balloon.State.GROWING) {
                activeBalloon.updateGrowing(Gdx.graphics.getDeltaTime(), touchX, touchY);
            }
            return true;
        }

        @Override public boolean touchUp (int screenX, int screenY, int pointer, int button) {
            if (!touching) return false;
            touching = false;
            if (activeBalloon != null && activeBalloon.state == Balloon.State.GROWING) {
                activeBalloon.release();
            }
            activeBalloon = null;
            return true;
        }
    }

    private void loseOneLife() {
        if (paused || gameOver) return;
        if (invulnTimer > 0f) return;
        lives--;
        invulnTimer = 1.25f;
        if (lives <= 0) gameOver = true;
    }

    @Override
    public void render(float dt) {
        if (!paused && !gameOver) {
            update(dt);
        }

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.setProjectionMatrix(cam.combined);
        batch.begin();

        // Background
        batch.draw(game.assets.background, 0, 0, WORLD_W, WORLD_H);

        // Mascot
        batch.draw(game.assets.mascot, 16, 16, 288, 267);

        // Balloons
        for (Balloon b : balloons) b.render(batch);

        // Bees
        for (Bee bee : bees) bee.render(batch);

        // UI buttons
        Texture volIcon = (game.music.getVolume() > 0.01f) ? game.assets.volOn : game.assets.volOff;
        batch.draw(volIcon, btnVolume.x, btnVolume.y, btnVolume.width, btnVolume.height);
        batch.draw(paused ? game.assets.play : game.assets.pause, btnPause.x, btnPause.y, btnPause.width, btnPause.height);
        batch.draw(game.assets.back, btnBack.x, btnBack.y, btnBack.width, btnBack.height);

        // Score (top-left)
        game.assets.font.draw(batch, "Score: " + score, 20, WORLD_H - 20);

        // Lives (top-center)
        int showLives = Math.max(lives, 0);
        float lifeW = 40f, lifeH = 40f;
        float totalW = showLives * (lifeW + 8f) - 8f;
        float baseX = (WORLD_W - totalW) / 2f;
        float baseY = WORLD_H - 58f;
        for (int i = 0; i < showLives; i++) {
            batch.draw(game.assets.life, baseX + i * (lifeW + 8f), baseY, lifeW, lifeH);
        }

        // Touch ripple while holding
        if (touching) {
            float s = 120;
            batch.draw(game.assets.touch, touchX - s/2f, touchY - s/2f, s, s);
        }

        // Overlays
        if (paused) {
            game.assets.font.draw(batch, "PAUSED", WORLD_W/2f, WORLD_H/2f + 20, 0, Align.center, false);
            game.assets.font.draw(batch, "Tap Play", WORLD_W/2f, WORLD_H/2f - 30, 0, Align.center, false);
        }
        if (gameOver) {
            game.assets.font.draw(batch, "GAME OVER", WORLD_W/2f, WORLD_H/2f + 40, 0, Align.center, false);
            game.assets.font.draw(batch, "Tap to restart", WORLD_W/2f, WORLD_H/2f - 10, 0, Align.center, false);
        }

        batch.end();
    }

    private void update(float dt) {
        if (invulnTimer > 0f) invulnTimer -= dt;

        // Update bees
        for (Bee bee : bees) {
            bee.update(dt, WORLD_W, WORLD_H);
        }

        // Single-frame gating: check finger and balloons against ANY bee,
        // then apply at most one life loss per frame.
        boolean fingerHitAnyBee = false;
        if (touching) {
            for (Bee bee : bees) {
                if (bee.bounds().contains(touchX, touchY)) { fingerHitAnyBee = true; break; }
            }
        }

        boolean balloonHitAnyBee = false;

        // Balloons
        for (int i = balloons.size - 1; i >= 0; i--) {
            Balloon b = balloons.get(i);

            if (b.state == Balloon.State.GROWING && touching && b == activeBalloon) {
                b.updateGrowing(dt, touchX, touchY);
            } else {
                b.update(dt);
            }

            // Pop on ANY bee
            if (b.state != Balloon.State.POPPING) {
                for (Bee bee : bees) {
                    if (b.overlaps(bee.bounds())) {
                        b.pop();
                        balloonHitAnyBee = true;
                        break;
                    }
                }
            }

            // Score when leaving top
            if (b.outTop(WORLD_H) && b.state != Balloon.State.DEAD) {
                score += 1;
                b.state = Balloon.State.DEAD;
            }

            if (b.state == Balloon.State.DEAD) balloons.removeIndex(i);
        }

        // Apply at most one life loss per frame
        if ((fingerHitAnyBee || balloonHitAnyBee) && invulnTimer <= 0f && !paused && !gameOver) {
            loseOneLife();
        }
    }

    private void reset() {
        balloons.clear();
        paused = false;
        gameOver = false;
        score = 0;

        lives = 3;
        invulnTimer = 0f;

        touching = false;
        activeBalloon = null;

        // Re-read bee count and respawn
        bees.clear();
        int beeCount = Math.max(1, Math.min(3, game.prefs.getInteger("bee_count", 1)));
        float[] xs = new float[]{ WORLD_W*0.25f - 52f, WORLD_W*0.5f - 52f, WORLD_W*0.75f - 52f };
        float startY = WORLD_H * 0.65f;
        for (int i = 0; i < beeCount; i++) {
            Bee b = new Bee(game.assets, xs[i], startY - i * 60f);
            bees.add(b);
        }
    }
}
