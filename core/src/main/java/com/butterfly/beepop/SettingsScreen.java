// core/src/com/butterfly/beepop/screens/SettingsScreen.java
package com.butterfly.beepop;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;

public class SettingsScreen extends ScreenAdapter {
    private static final float W = 600f, H = 900f;

    private final BeePopGame game;
    private final OrthographicCamera cam;

    // Back (outside board), as before
    private final Rectangle backBtn = new Rectangle(16, H - 16 - 96, 96, 96);

    // Board
    private static final float BW = 500f, BH = 560f;
    private final float bx = (W - BW) / 2f;
    private final float by = (H - BH) / 2f;

    // MUSIC row (label left, toggle right)
    private final float rowPadX = 28f;        // inner left/right padding inside the board
    private final float musicRowY;            // baseline for the row
    private final Rectangle volBtn;           // tap target for volume icon

    // BEE COUNT section
    private final float beeLabelY;            // label baseline
    private final Rectangle bee1Rect, bee2Rect, bee3Rect; // image tap targets
    private final float beeW = 72f, beeH = 75f;           // bee image size (compact)
    private final float beeGap = 112f;                    // distance between bee centers
    private int beeCount;                                  // 1..3

    public SettingsScreen(BeePopGame game) {
        this.game = game;
        this.cam = new OrthographicCamera();
        cam.setToOrtho(false, W, H);

        beeCount = clamp(game.prefs.getInteger("bee_count", 1), 1, 3);

        // Layout (top -> bottom inside board)
        // Title sits at by+BH-30 (drawn in render)
        // MUSIC row well below the title:
        musicRowY = by + BH - 110f;

        // Volume icon at right side of row, aligned with inner padding
        float volW = 92f, volH = 97f;
        float volX = bx + BW - rowPadX - volW;
        float volY = musicRowY - volH + 8f; // slight nudge so icon sits nicely with label baseline
        volBtn = new Rectangle(volX, volY, volW, volH);

        // Bee Count label and photos below Music row (ample spacing)
        beeLabelY = by + BH - 220f;

        float beesCenterY = beeLabelY - 80f;              // row of bees under the label
        float centerX = W / 2f;

        bee2Rect = centered(centerX,           beesCenterY, beeW, beeH);
        bee1Rect = centered(centerX - beeGap,  beesCenterY, beeW, beeH);
        bee3Rect = centered(centerX + beeGap,  beesCenterY, beeW, beeH);

        Gdx.input.setInputProcessor(new Input());
    }

    private Rectangle centered(float cx, float cy, float w, float h) {
        return new Rectangle(cx - w/2f, cy - h/2f, w, h);
    }

    private class Input extends InputAdapter {
        @Override public boolean touchUp (int sx, int sy, int p, int b) {
            Vector3 v = cam.unproject(new Vector3(sx, sy, 0));

            if (backBtn.contains(v.x, v.y)) {
                game.setScreen(new MainMenuScreen(game));
                return true;
            }
            if (volBtn.contains(v.x, v.y)) {
                game.toggleMute();
                return true;
            }
            if (bee1Rect.contains(v.x, v.y)) { setBeeCount(1); return true; }
            if (bee2Rect.contains(v.x, v.y)) { setBeeCount(2); return true; }
            if (bee3Rect.contains(v.x, v.y)) { setBeeCount(3); return true; }

            return true;
        }
    }

    private void setBeeCount(int n) {
        beeCount = clamp(n, 1, 3);
        game.prefs.putInteger("bee_count", beeCount);
        game.prefs.flush();
    }

    @Override
    public void render(float dt) {
        Gdx.gl.glClearColor(0,0,0,1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setProjectionMatrix(cam.combined);
        game.batch.begin();

        // Background + Board
        game.batch.draw(game.assets.background, 0, 0, W, H);
        game.batch.draw(game.assets.circle, bx, by, BW, BH);

        // Title
        game.assets.font.draw(game.batch, "SETTINGS", W/2f, by + BH - 30f, 0, Align.center, false);

        // MUSIC row
        // Label on the LEFT side of the row
        game.assets.font.draw(game.batch, "Music", bx + rowPadX, musicRowY, 0, Align.left, false);
        // Toggle icon on the RIGHT side of the row
        boolean musicOn = game.music.getVolume() > 0.01f;
        game.batch.draw(musicOn ? game.assets.volOn : game.assets.volOff, volBtn.x, volBtn.y, volBtn.width, volBtn.height);

        // BEE COUNT label
        game.assets.font.draw(game.batch, "Bee Count", W/2f, beeLabelY, 0, Align.center, false);

        // Bee photos row (no background plates, no extra captions)
        drawBee(bee1Rect, 1, beeCount == 1);
        drawBee(bee2Rect, 2, beeCount == 2);
        drawBee(bee3Rect, 3, beeCount == 3);

        // Back button
        game.batch.draw(game.assets.back, backBtn.x, backBtn.y, backBtn.width, backBtn.height);

        game.batch.end();
    }

    private void drawBee(Rectangle r, int index, boolean selected) {
        // Alternate left/right sprites for variation
        boolean right = (index % 2 == 0);
        float scale = selected ? 1.08f : 1.00f;      // subtle emphasis without extra UI noise
        float dw = r.width * scale, dh = r.height * scale;
        float dx = r.x + (r.width - dw)/2f;
        float dy = r.y + (r.height - dh)/2f;
        game.batch.draw(right ? game.assets.beeRight : game.assets.beeLeft, dx, dy, dw, dh);
        // (Deliberately no “Tap” / “Selected” text and no background plate.)
    }

    private static int clamp(int v, int a, int b) {
        return Math.max(a, Math.min(b, v));
    }
}
