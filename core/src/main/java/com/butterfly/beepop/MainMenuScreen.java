// core/src/com/butterfly/beepop/screens/MainMenuScreen.java
package com.butterfly.beepop;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.math.Vector3;


public class MainMenuScreen extends ScreenAdapter {
    private static final float W = 600f, H = 900f;

    private final BeePopGame game;
    private final OrthographicCamera cam;
    private final Array<BalloonButton> buttons = new Array<>();
    private BalloonButton launching = null;

    // Title safe area: keep balloons below this y so the title is never covered
    private static final float TITLE_BASELINE_Y = H - 36f;  // where we draw the title text
    private static final float TITLE_SAFE_TOP   = H - 80f;  // max balloon top allowed

    public MainMenuScreen(BeePopGame game) {
        this.game = game;
        cam = new OrthographicCamera();
        cam.setToOrtho(false, W, H);

        // Slightly smaller balloons to guarantee no overlap with title
        float bw = 190f, bh = 240f;

        // Two columns, zig-zag rows
        float leftX  = 54f;
        float rightX = W - 54f - bw;

        // Compute top-row Y so that (y + bh) <= TITLE_SAFE_TOP
        float yTop = TITLE_SAFE_TOP - bh; // ensures no overlap with title
        // Stagger the other rows
        float yTopL    = yTop;         // PLAY (left, highest)
        float yTopR    = yTop - 60f;   // RULES (right, slightly lower)
        float yBottomL = 320f;         // SETTINGS (left)
        float yBottomR = 240f;         // EXIT (right, lowest)

        buttons.add(new BalloonButton(game.assets.yellowBalloon, game.assets.font, "PLAY",     leftX,  yTopL,    bw, bh));
        buttons.add(new BalloonButton(game.assets.greenBalloon,  game.assets.font, "RULES",    rightX, yTopR,    bw, bh));
        buttons.add(new BalloonButton(game.assets.blueBalloon,   game.assets.font, "SETTINGS", leftX,  yBottomL, bw, bh));
        buttons.add(new BalloonButton(game.assets.yellowBalloon, game.assets.font, "EXIT",     rightX, yBottomR, bw, bh));

        Gdx.input.setInputProcessor(new Input());
    }

    private class Input extends InputAdapter {
        @Override public boolean touchDown (int sx, int sy, int p, int b) {
            Vector3 v = cam.unproject(new Vector3(sx, sy, 0));
            if (launching != null) return true;
            for (BalloonButton btn : buttons) {
                if (btn.contains(v.x, v.y)) { btn.press(); break; }
            }
            return true;
        }
        @Override public boolean touchUp (int sx, int sy, int p, int b) {
            Vector3 v = cam.unproject(new Vector3(sx, sy, 0));
            if (launching != null) return true;

            for (BalloonButton btn : buttons) {
                if (btn.contains(v.x, v.y) && btn.state == BalloonButton.State.PRESSED) {
                    btn.releaseToLaunch();
                    launching = btn;
                    break;
                }
            }
            for (BalloonButton btn : buttons) {
                if (btn != launching && btn.state == BalloonButton.State.PRESSED) btn.state = BalloonButton.State.IDLE;
            }
            return true;
        }
        @Override public boolean touchDragged (int sx, int sy, int p) { return false; }
    }

    @Override
    public void render(float dt) {
        for (BalloonButton btn : buttons) btn.update(dt);
        if (launching != null && launching.offTop(H)) {
            switch (buttons.indexOf(launching, true)) {
                case 0: game.setScreen(new GameScreen(game));     break; // PLAY
                case 1: game.setScreen(new RulesScreen(game));    break; // RULES
                case 2: game.setScreen(new SettingsScreen(game)); break; // SETTINGS
                case 3: Gdx.app.exit();                           break; // EXIT
            }
        }

        Gdx.gl.glClearColor(0,0,0,1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        game.batch.setProjectionMatrix(cam.combined);
        game.batch.begin();

        // Background
        game.batch.draw(game.assets.background, 0, 0, W, H);

        // Title (drawn high enough that balloons can't overlap)
        game.assets.font.draw(game.batch, "BeePop Balloons", W/2f, TITLE_BASELINE_Y, 0,
            com.badlogic.gdx.utils.Align.center, false);

        // Buttons
        for (BalloonButton btn : buttons) btn.render(game.batch);

        // Mascot
        game.batch.draw(game.assets.mascot, 16, 16, 288, 267);

        game.batch.end();
    }
}
