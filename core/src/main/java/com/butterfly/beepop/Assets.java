package com.butterfly.beepop;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class Assets extends AssetManager {
    public Texture background, mascot, yellowBalloon, greenBalloon, blueBalloon;
    public Texture exp1, exp2, exp3, beeLeft, beeRight, touch, volOn, volOff, play, pause, circle;
    public Texture back; // NEW
    public BitmapFont font;
    public Texture life;   // NEW
    public void loadAll() {
        // simple Textures (linear filtering set later)
        background    = new Texture("background.png");
        mascot        = new Texture("mascot.png");
        yellowBalloon = new Texture("yellow_balloon.png");
        greenBalloon  = new Texture("green_balloon.png");
        blueBalloon   = new Texture("blue_balloon.png");
        exp1          = new Texture("explosion1.png");
        exp2          = new Texture("explosion2.png");
        exp3          = new Texture("explosion3.png");
        beeLeft       = new Texture("bee_left.png");
        beeRight      = new Texture("bee_right.png");
        touch         = new Texture("touch.png");
        volOn         = new Texture("volume_on.png");
        volOff        = new Texture("volume_off.png");
        play          = new Texture("play.png");
        pause         = new Texture("pause.png");
        circle        = new Texture("circle_rounded_image.png");
        back         = new Texture("back.png"); // NEW
        life = new Texture("life.png");   // NEW
        // Font (one time generation)
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(com.badlogic.gdx.Gdx.files.internal("game_font.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = 48;
        p.borderWidth = 2;
        p.shadowOffsetX = 2;
        p.shadowOffsetY = 2;
        font = gen.generateFont(p);
        gen.dispose();
    }

    public void finishLoading() { /* no-op; keeping API parity */ }

    public void dispose() {
        super.dispose();
        back.dispose(); // NEW
        background.dispose(); mascot.dispose();
        yellowBalloon.dispose(); greenBalloon.dispose(); blueBalloon.dispose();
        exp1.dispose(); exp2.dispose(); exp3.dispose();
        beeLeft.dispose(); beeRight.dispose();
        touch.dispose(); volOn.dispose(); volOff.dispose(); play.dispose(); pause.dispose(); circle.dispose();
        font.dispose();
        life.dispose(); // NEW
    }
}
