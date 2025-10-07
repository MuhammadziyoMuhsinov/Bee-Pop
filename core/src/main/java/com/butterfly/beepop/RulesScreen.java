// core/src/com/butterfly/beepop/screens/RulesScreen.java
package com.butterfly.beepop;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.butterfly.beepop.BeePopGame;

public class RulesScreen extends ScreenAdapter {
    private static final float W = 600f, H = 900f;

    private final BeePopGame game;
    private final OrthographicCamera cam;

    // Back button at top-left
    private final Rectangle backBtn = new Rectangle(16, H - 16 - 96, 96, 96);

    // Board (same size/position as Settings)
    private static final float BW = 500f, BH = 560f;
    private final float bx = (W - BW) / 2f;
    private final float by = (H - BH) / 2f;

    // Text content (ASCII only — no bullet glyphs, to avoid squares)
    private final String rulesText =
        "1) Hold your finger to blow a balloon.\n" +
            "2) Release to let it fly upward.\n" +
            "3) Avoid bees: if your finger or any balloon hits a bee, you lose 1 life.\n" +
            "4) Balloons that reach the top give +1 score.\n" +
            "5) You have 3 lives and a short invulnerability after each hit.\n" +
            "Tip: Bigger balloons rise faster.";

    public RulesScreen(BeePopGame game) {
        this.game = game;
        cam = new OrthographicCamera();
        cam.setToOrtho(false, W, H);
        Gdx.input.setInputProcessor(new Input());
    }

    private class Input extends InputAdapter {
        @Override public boolean touchUp (int sx, int sy, int p, int b) {
            Vector3 v = cam.unproject(new Vector3(sx, sy, 0));
            if (backBtn.contains(v.x, v.y)) {
                game.setScreen(new MainMenuScreen(game));
                return true;
            }
            return true;
        }
    }

    @Override
    public void render(float dt) {
        Gdx.gl.glClearColor(0,0,0,1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setProjectionMatrix(cam.combined);
        game.batch.begin();

        // Background
        game.batch.draw(game.assets.background, 0, 0, W, H);

        // Board
        game.batch.draw(game.assets.circle, bx, by, BW, BH);

        // Title
        game.assets.font.draw(game.batch, "RULES", W/2f, by + BH - 30f, 0, Align.center, false);

        // --- Wrapped instructions inside the board ---
        // Safe text box inside the circle board
        float pad = 40f;                        // inner margin from board edge
        float textX = bx + pad;
        float textW = BW - pad * 2f;
        float textTop = by + BH - 80f;          // below the title
        float textBottom = by + 40f;            // keep margin from bottom
        float availH = textTop - textBottom;

        // Auto scale font down until it fits the available height
        float originalScale = game.assets.font.getData().scaleX;
        GlyphLayout layout = new GlyphLayout();
        float scale = 0.60f;                    // start small
        for (float s = 0.70f; s >= 0.45f; s -= 0.02f) {
            game.assets.font.getData().setScale(s);
            layout.setText(game.assets.font, rulesText, game.assets.font.getColor(), textW, Align.left, true);
            if (layout.height <= availH) { scale = s; break; }
        }
        game.assets.font.getData().setScale(scale);

        // Draw wrapped text starting from the top of the text area
        game.assets.font.draw(game.batch, rulesText, textX, textTop, textW, Align.left, true);

        // Reset font scale so other screens stay normal
        game.assets.font.getData().setScale(originalScale);

        // Back button
        game.batch.draw(game.assets.back, backBtn.x, backBtn.y, backBtn.width, backBtn.height);

        game.batch.end();
    }
}
